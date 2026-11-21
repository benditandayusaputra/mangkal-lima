package id.mangkal.plan;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum PlanStatus {
    ACTIVE,
    SUPERSEDED,
    DAY_OFF,
    SOLD_OUT,
    CANCELLED
}
