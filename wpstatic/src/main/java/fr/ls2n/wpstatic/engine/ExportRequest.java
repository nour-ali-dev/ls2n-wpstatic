package fr.ls2n.wpstatic.engine;

import java.net.URI;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** The caller supplies an authorized destination and only a trusted baseline for this site. */
public record ExportRequest(
        UUID exportId,
        UUID siteId,
        URI sourceUrl,
        String publicDomain,
        Path destinationPath,
        boolean forceFullExport,
        Optional<Map<String, String>> previousResources
) {
    public ExportRequest {
        Objects.requireNonNull(exportId, "exportId");
        Objects.requireNonNull(siteId, "siteId");
        Objects.requireNonNull(sourceUrl, "sourceUrl");
        Objects.requireNonNull(publicDomain, "publicDomain");
        Objects.requireNonNull(destinationPath, "destinationPath");
        previousResources = previousResources.map(Map::copyOf);
    }
}
