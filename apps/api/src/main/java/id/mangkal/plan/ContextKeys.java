package id.mangkal.plan;

import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.HourBucket;

final class ContextKeys {

    private ContextKeys() {}

    record BaseKey(long cell, DayType dayType, int hour) {}

    record QualityKey(long cell, HourBucket bucket, DayClass dayClass) {}

    record FeedbackKey(long cell, HourBucket bucket) {}
}
