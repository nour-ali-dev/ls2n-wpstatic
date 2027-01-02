package fr.ls2n.wpstatic.engine;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** An absent resource map means hashes are unavailable. Never clear a baseline on absence. */
public record ExportResult(
        UUID exportId,
        ExportStatus status,
        Duration duration,
        Optional<String> errorMessage,
        List<String> warnings,
        List<String> logs,
        Optional<Map<String, String>> resources,
        PublicationState publicationState
) {
    public ExportResult {
        Objects.requireNonNull(exportId, "exportId");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(duration, "duration");
        Objects.requireNonNull(publicationState, "publicationState");
        warnings = List.copyOf(warnings);
        logs = List.copyOf(logs);
        resources = resources.map(Map::copyOf);
        if ((status == ExportStatus.FAILED) != errorMessage.isPresent()) {
            throw new IllegalArgumentException("Only a failed export must include an error message");
        }
        if (status == ExportStatus.UNCHANGED && publicationState != PublicationState.NOT_PUBLISHED) {
            throw new IllegalArgumentException("An unchanged export cannot publish a release");
        }
        if (status == ExportStatus.FAILED && publicationState == PublicationState.VERIFIED) {
            throw new IllegalArgumentException("A failed export cannot confirm publication");
        }
    }
}
