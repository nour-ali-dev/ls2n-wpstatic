package fr.ls2n.wpstatic.engine;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.ls2n.wpstatic.ExportService;
import fr.ls2n.wpstatic.ResultatExport;
import fr.ls2n.wpstatic.Site;
import fr.ls2n.wpstatic.SiteValidator;
import fr.ls2n.wpstatic.engine.legacy.LegacyExportEngineAdapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LegacyExportEngineAdapterTest {
    private final ExportService service = mock(ExportService.class);
    private final ExportEngine engine = new LegacyExportEngineAdapter(service, new SiteValidator());
    private final UUID exportId = UUID.randomUUID();
    private final UUID siteId = UUID.randomUUID();
    private final URI source = URI.create("https://source.example.org/team/");
    private final String domain = "public.example.org";

    @TempDir
    Path directory;

    @Test
    void exportsEvenWithABaselineAndNeverClaimsVerifiedPublication() {
        var baseline = new HashMap<>(Map.of(source.toString(), "a".repeat(64)));
        var request = new ExportRequest(exportId, siteId, source, domain, directory, false,
                Optional.of(baseline));
        baseline.clear();
        var site = new Site(source.toString(), domain, directory.toString());
        when(service.exportSite(site)).thenReturn(new ResultatExport(site, true, Duration.ofSeconds(2)));

        var result = engine.export(request);

        verify(service).exportSite(site);
        assertEquals(exportId, result.exportId());
        assertEquals(ExportStatus.SUCCESS, result.status());
        assertEquals(Duration.ofSeconds(2), result.duration());
        assertEquals(PublicationState.UNVERIFIED, result.publicationState());
        assertTrue(result.errorMessage().isEmpty());
        assertFalse(result.warnings().isEmpty());
        assertTrue(result.resources().isEmpty());
        assertTrue(result.logs().isEmpty());
        assertEquals(1, request.previousResources().orElseThrow().size());
        assertThrows(UnsupportedOperationException.class, () -> result.warnings().clear());
    }

    @Test
    void failedScriptDoesNotProveThePreviousReleaseIsIntact() {
        var request = new ExportRequest(exportId, siteId, source, domain, directory, true, Optional.empty());
        var site = new Site(source.toString(), domain, directory.toString());
        when(service.exportSite(site)).thenReturn(new ResultatExport(site, false, Duration.ofSeconds(1)));

        var result = engine.export(request);

        assertEquals(ExportStatus.FAILED, result.status());
        assertEquals(PublicationState.UNVERIFIED, result.publicationState());
        assertTrue(result.errorMessage().isPresent());
        assertTrue(result.resources().isEmpty());
    }

    @Test
    void neverHandsTheWorkingDirectoryOrItsAncestorsToTheReplacementScript() {
        for (var destination : new Path[] {Path.of("."), Path.of(".."), directory.getRoot()}) {
            var request = new ExportRequest(exportId, siteId, source, domain, destination, true, Optional.empty());
            assertEquals(PublicationState.NOT_PUBLISHED, engine.export(request).publicationState());
        }
        verifyNoInteractions(service);
    }

    @Test
    void rejectsCredentialsBeforeTheScriptCanPrintThem() {
        var request = new ExportRequest(exportId, siteId, URI.create("https://user:secret@example.org"),
                domain, directory, true, Optional.empty());

        var result = engine.export(request);

        assertEquals(ExportStatus.FAILED, result.status());
        assertEquals(PublicationState.NOT_PUBLISHED, result.publicationState());
        assertFalse(result.toString().contains("secret"));
        verifyNoInteractions(service);
    }

    @Test
    void rejectsLinkedDestinationsAndLinkedParents() throws java.io.IOException {
        var target = Files.createDirectory(directory.resolve("real"));
        var link = Files.createSymbolicLink(directory.resolve("link"), target);
        for (var destination : new Path[] {link, link.resolve("site")}) {
            var request = new ExportRequest(exportId, siteId, source, domain, destination, true, Optional.empty());
            assertEquals(PublicationState.NOT_PUBLISHED, engine.export(request).publicationState());
        }
        verifyNoInteractions(service);
    }

    @Test
    void rejectsInvalidInputBeforeLaunchingTheScript() {
        var request = new ExportRequest(exportId, siteId, URI.create("ftp://invalid.example.org"),
                domain, directory, false, Optional.empty());

        var result = engine.export(request);

        assertEquals(ExportStatus.FAILED, result.status());
        assertEquals(PublicationState.NOT_PUBLISHED, result.publicationState());
        assertTrue(result.errorMessage().isPresent());
        verifyNoInteractions(service);
    }
}
