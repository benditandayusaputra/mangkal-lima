package id.mangkal.evaluation;

public record CalibrationBucket(int decile, double meanScore, int reports, double ramaiShare, double sepiShare) {}
