package id.mangkal.conversation;

import id.mangkal.geo.GeoPoint;
import id.mangkal.report.DayOutcome;
import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportValue;
import java.time.LocalDate;
import java.util.UUID;

sealed interface Command {

    Reply reply(Replies replies, Turn turn);

    default boolean isSmallTalk() {
        return false;
    }

    record Listen() implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.plans().listen(turn);
        }
    }

    record DayOff() implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.plans().dayOff(turn);
        }
    }

    record SoldOut() implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.plans().soldOut(turn);
        }
    }

    record Report(UUID stopId, ReportValue value) implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.reports().report(turn, this);
        }
    }

    record MoreReasons(UUID reportId) implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.reports().moreReasons(turn, this);
        }
    }

    record Reason(UUID reportId, ReportReason reason) implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.reports().reason(turn, this);
        }
    }

    record VisitHere() implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.visits().visitHere(turn);
        }
    }

    record Outcome(LocalDate date, DayOutcome outcome) implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.visits().dayOutcome(turn, this);
        }
    }

    record SharedLocation(GeoPoint location) implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.visits().askVisit(turn, this);
        }
    }

    record FreeText(String text) implements Command {

        @Override
        public boolean isSmallTalk() {
            return true;
        }

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.reports().noteOrHelp(turn);
        }
    }

    record Voice() implements Command {

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.reports().noteOrHelp(turn);
        }
    }

    record Unknown() implements Command {

        @Override
        public boolean isSmallTalk() {
            return true;
        }

        @Override
        public Reply reply(Replies replies, Turn turn) {
            return replies.plans().help(turn);
        }
    }
}
