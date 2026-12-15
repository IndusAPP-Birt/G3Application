package eus.birtlh.g3.dashboard.dto;

public record IncidentsByStatusResponse(
        long open,
        long assigned,
        long inProgress,
        long resolved,
        long closed
) {
}
