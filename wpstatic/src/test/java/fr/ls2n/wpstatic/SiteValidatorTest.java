package fr.ls2n.wpstatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SiteValidatorTest {

    @TempDir
    Path tmp;

    private final SiteValidator validator = new SiteValidator();

    @Test
    void accepteUnSiteValideDontLeDossierNExistePasEncore() {
        var site = new Site("https://example.com/", "example.com", tmp.resolve("export/site").toString());

        assertEquals(List.of(), validator.validate(site));
    }

    @Test
    void signaleChaqueChampVide() {
        var site = new Site("  ", null, "\t");

        var erreurs = validator.validate(site);

        assertEquals(3, erreurs.size());
    }

    @Test
    void valideLeFormatEtLHoteDeLUrl() {
        var sansSchema = new Site("ftp://example.com", "example.com", tmp.toString());
        var sansHote = new Site("https:///page", "example.com", tmp.toString());
        var malFormee = new Site("https://example.com:port", "example.com", tmp.toString());

        assertFalse(validator.validate(sansSchema).isEmpty());
        assertFalse(validator.validate(sansHote).isEmpty());
        assertFalse(validator.validate(malFormee).isEmpty());
    }

    @Test
    void refuseUnDomaineAvecSchemaSlashOuEspace() {
        for (String domaine : List.of("https://example.com", "example.com/path", "example .com")) {
            assertFalse(validator.validate(new Site("https://example.com", domaine, tmp.toString())).isEmpty());
        }
    }

    @Test
    void refuseUnDossierDontLeParentExistantNestPasUnDossier() throws Exception {
        Path fichier = Files.writeString(tmp.resolve("fichier"), "contenu");

        var erreurs = validator.validate(
                new Site("https://example.com", "example.com", fichier.resolve("site").toString()));

        assertTrue(erreurs.stream().anyMatch(erreur -> erreur.contains("écriture")));
    }
}
