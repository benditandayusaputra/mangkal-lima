package id.mangkal.evaluation;

enum InterviewLabel {
    RAMAI(2),
    BIASA(1),
    SEPI(0),
    DIHINDARI(-1);

    private final int rank;

    InterviewLabel(int rank) {
        this.rank = rank;
    }

    int rank() {
        return rank;
    }
}
