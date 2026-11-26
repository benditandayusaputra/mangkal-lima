package id.mangkal.evaluation;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

record InterviewRow(
        LocalDate interviewedOn,
        String respondentCode,
        ProductType product,
        String vehicle,
        String ageGroup,
        GeoPoint spot,
        int hourFrom,
        int hourTo,
        InterviewLabel label,
        @Nullable String reason) {}
