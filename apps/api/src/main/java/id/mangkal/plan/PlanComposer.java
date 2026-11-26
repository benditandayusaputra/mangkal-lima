package id.mangkal.plan;

import id.mangkal.data.ActiveModel;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import id.mangkal.geo.TravelMatrix;
import id.mangkal.geo.TravelProfile;
import id.mangkal.geo.TravelTimeService;
import id.mangkal.planner.OrienteeringPlanner;
import id.mangkal.planner.PlanLimits;
import id.mangkal.planner.PlanRequest;
import id.mangkal.planner.PlanResult;
import id.mangkal.planner.PlannedStop;
import id.mangkal.planner.PlannerSettings;
import id.mangkal.planner.TrialPlan;
import id.mangkal.planner.TrialSwap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

@Component
class PlanComposer {

    private final CandidateRepository candidates;
    private final PlanningContextLoader contexts;
    private final PlanningContextRepository history;
    private final TravelTimeService travel;
    private final StopFactory stops;
    private final ActiveModel model;
    private final H3Grid grid;

    PlanComposer(
            CandidateRepository candidates,
            PlanningContextLoader contexts,
            PlanningContextRepository history,
            TravelTimeService travel,
            StopFactory stops,
            ActiveModel model,
            H3Grid grid) {
        this.candidates = candidates;
        this.contexts = contexts;
        this.history = history;
        this.travel = travel;
        this.stops = stops;
        this.model = model;
        this.grid = grid;
    }

    ComposedPlan compose(ComposeRequest request, String version) {
        PlanningVendor vendor = request.vendor();
        List<StopCandidate> pool = bestPerCell(candidates.within(
                vendor.home(), model.vehicle(vendor.vehicle()).rangeMeters(),
                request.window().start().toLocalDate(), vendor.id()));
        if (pool.isEmpty() || request.window().slots() < model.planner().minStaySlots()) {
            return ComposedPlan.INFEASIBLE;
        }
        Set<Long> cells = pool.stream().map(StopCandidate::cell).collect(Collectors.toUnmodifiableSet());
        PlanningContext context = contexts.load(vendor, request.window(), cells, version);
        SlotScorer scorer = new SlotScorer(model, context, grid);
        List<ScoredCandidate> scored = rank(pool, scorer, request.window());
        PlanRequest planRequest = planRequest(scored, request);
        return new OrienteeringPlanner()
                .plan(planRequest)
                .map(main -> assemble(new Assembly(request, scored, planRequest, scorer), main))
                .orElse(ComposedPlan.INFEASIBLE);
    }

    private ComposedPlan assemble(Assembly assembly, PlanResult main) {
        Optional<TrialPlan> trial = trialFor(assembly, main);
        PlanResult chosen = trial.map(TrialPlan::plan).orElse(main);
        int trialIndex = trial.map(TrialPlan::trialStopIndex).orElse(-1);
        List<ComposedStop> mainStops = stops.build(assembly, chosen.stops(), StopRoute.MAIN, trialIndex);
        List<ComposedStop> backup = backupFor(assembly, chosen.first())
                .map(result -> stops.build(assembly, result.stops(), StopRoute.BACKUP, -1))
                .orElse(List.of());
        return new ComposedPlan(mainStops, backup);
    }

    private Optional<PlanResult> backupFor(Assembly assembly, PlannedStop first) {
        long firstCell = assembly.scored().get(first.candidate()).candidate().cell();
        Set<Long> excluded = new HashSet<>(grid.disk(firstCell, 1));
        List<Integer> kept = IntStream.range(0, assembly.scored().size())
                .filter(index -> !excluded.contains(
                        assembly.scored().get(index).candidate().cell()))
                .boxed()
                .toList();
        if (kept.isEmpty()) {
            return Optional.empty();
        }
        List<ScoredCandidate> subset = kept.stream().map(assembly.scored()::get).toList();
        return new OrienteeringPlanner()
                .plan(planRequest(subset, assembly.request()))
                .map(result -> remap(result, kept));
    }

    private Optional<TrialPlan> trialFor(Assembly assembly, PlanResult main) {
        PlanningVendor vendor = assembly.request().vendor();
        if (!vendor.isTrialOptIn()) {
            return Optional.empty();
        }
        Set<UUID> visited = history.recentlyVisitedStops(
                vendor.id(),
                assembly.request()
                        .window()
                        .start()
                        .toLocalDate()
                        .minusDays(model.planner().trialLookbackDays()));
        Set<Integer> trialCandidates = IntStream.range(0, assembly.scored().size())
                .filter(index -> !assembly.scored().get(index).isSupported())
                .filter(index -> !visited.contains(
                        assembly.scored().get(index).candidate().stopPointId()))
                .boxed()
                .collect(Collectors.toUnmodifiableSet());
        return new TrialSwap(model.planner().trialMaxLossShare()).apply(main, assembly.planRequest(), trialCandidates);
    }

    private List<ScoredCandidate> rank(List<StopCandidate> pool, SlotScorer scorer, WorkWindow window) {
        return pool.stream()
                .map(candidate -> scoreCandidate(candidate, scorer, window))
                .sorted(Comparator.comparingDouble(ScoredCandidate::best).reversed())
                .limit(model.planner().candidateLimit())
                .toList();
    }

    private ScoredCandidate scoreCandidate(StopCandidate candidate, SlotScorer scorer, WorkWindow window) {
        double[] values = IntStream.range(0, window.slots())
                .mapToDouble(
                        slot -> scorer.score(candidate, window.slotStart(slot)).value())
                .toArray();
        SlotScore first = scorer.score(candidate, window.start());
        boolean isSupported =
                model.formula().isSupportedByReports(first.quality().reports(), candidate.poiCount());
        return new ScoredCandidate(candidate, values, isSupported);
    }

    private PlanRequest planRequest(List<ScoredCandidate> scored, ComposeRequest request) {
        PlannerSettings settings = model.planner();
        TravelProfile profile = new TravelProfile(
                model.vehicle(request.vendor().vehicle()).speedMetersPerMinute(),
                settings.roadFactor(),
                settings.slotMinutes());
        List<GeoPoint> locations =
                scored.stream().map(item -> item.candidate().location()).toList();
        TravelMatrix matrix = travel.matrix(request.startPoint(), locations, profile);
        return new PlanRequest(
                scored.stream().map(ScoredCandidate::slotValues).toList(),
                matrix.fromHomeSlots(),
                matrix.betweenSlots(),
                new PlanLimits(request.maxStops(), settings.minStaySlots(), settings.moveCostShare()));
    }

    private static PlanResult remap(PlanResult result, List<Integer> originalIndexes) {
        return new PlanResult(
                result.stops().stream()
                        .map(stop -> new PlannedStop(
                                originalIndexes.get(stop.candidate()), stop.startSlot(), stop.endSlot(), stop.value()))
                        .toList(),
                result.total());
    }

    private static List<StopCandidate> bestPerCell(List<StopCandidate> all) {
        Comparator<StopCandidate> preference = Comparator.comparing((StopCandidate candidate) -> !candidate.isPartner())
                .thenComparingDouble(StopCandidate::distanceToCenter);
        Map<Long, StopCandidate> byCell = all.stream()
                .collect(Collectors.toMap(
                        StopCandidate::cell,
                        Function.identity(),
                        (left, right) -> preference.compare(left, right) <= 0 ? left : right));
        return List.copyOf(byCell.values());
    }

    record Assembly(ComposeRequest request, List<ScoredCandidate> scored, PlanRequest planRequest, SlotScorer scorer) {

        Assembly {
            scored = List.copyOf(scored);
        }
    }
}
