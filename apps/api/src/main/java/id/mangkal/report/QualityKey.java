package id.mangkal.report;

import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.HourBucket;
import id.mangkal.scoring.ProductType;

record QualityKey(long cell, ProductType product, HourBucket bucket, DayClass dayClass) {

    static QualityKey of(long cell, ProductType product, int hour, DayType dayType) {
        return new QualityKey(cell, product, HourBucket.of(hour), DayClass.of(dayType));
    }
}
