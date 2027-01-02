package fr.ls2n.wpstatic.engine.legacy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import fr.ls2n.wpstatic.ExportService;
import fr.ls2n.wpstatic.Site;
import fr.ls2n.wpstatic.SiteValidator;
import fr.ls2n.wpstatic.engine.ExportEngine;
import fr.ls2n.wpstatic.engine.ExportRequest;
import fr.ls2n.wpstatic.engine.ExportResult;
import fr.ls2n.wpstatic.engine.ExportStatus;
import fr.ls2n.wpstatic.engine.PublicationState;

@Component
@ConditionalOnProperty(name = "wpstatic.export.engine", havingValue = "legacy", matchIfMissing = true)
public final class LegacyExportEngineAdapter implements ExportEngine {
    private final ExportService service;
    private final SiteValidator validator;

    public LegacyExportEngineAdapter(ExportService service, SiteValidator validator) {
        this.service = service;
        this.validator = validator;
    }

    // The V1 script replaces the output directory. Never follow links to a different destination.
    private static boolean unsafeDestination(Path destination) {
        if (Path.of("").toAbsolutePath().normalize().startsWith(destination)) {
            return true;
        }
        for (Path path = destination; path != null; path = path.getParent()) {
            if (Files.isSymbolicLink(path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ExportResult export(ExportRequest request) {
        var destination = request.destinationPath().toAbsolutePath().normalize();
        var site = new Site(request.sourceUrl().toString(), request.publicDomain(), destination.toString());
        // V1 prints the URL to inherited console output.
        if (request.sourceUrl().getRawUserInfo() != null || request.destinationPath().toString().isBlank()
                || unsafeDestination(destination)
                || !validator.validate(site).isEmpty()) {
            return new ExportResult(request.exportId(), ExportStatus.FAILED, Duration.ZERO,
                    Optional.of("Invalid site or destination"), List.of(), List.of(),
                    Optional.empty(), PublicationState.NOT_PUBLISHED);
        }

        // V1 always downloads, even with a baseline. Its script can accept partial downloads.
        var result = service.exportSite(site);
        boolean success = Boolean.TRUE.equals(result.succes());
        return new ExportResult(request.exportId(),
                success ? ExportStatus.SUCCESS : ExportStatus.FAILED,
                result.duree(),
                success ? Optional.empty() : Optional.of("Legacy export failed"),
                List.of("V1 cannot verify publication or provide resource hashes. Downloads may be incomplete."),
                List.of(), Optional.empty(), PublicationState.UNVERIFIED);
    }
}
