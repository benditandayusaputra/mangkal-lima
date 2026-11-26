package id.mangkal.admin;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum AdminJob {
    BASE_SCORES,
    DAILY_PLANS,
    WEATHER,
    QUALITY
}
