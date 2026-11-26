package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;

record ComposeRequest(PlanningVendor vendor, WorkWindow window, GeoPoint startPoint, int maxStops) {}
