package eus.birtlh.g3.dashboard.dto;

public record AdminDashboardResponse(
        long unassignedPreventives,
        long overduePreventives,
        long unassignedIncidents,
        long severeIncidentsPendingClosure
) {
}
