package fr.ls2n.wpstatic;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "wpstatic.console.enabled", havingValue = "true")
public class ConsoleRunner implements CommandLineRunner {

    private final ExportService exportService;
    private final CsvSiteReader csvSiteReader;
    private final SiteValidator siteValidator;

    public ConsoleRunner(ExportService exportService, CsvSiteReader csvSiteReader, SiteValidator siteValidator) {
        this.exportService = exportService;
        this.csvSiteReader = csvSiteReader;
        this.siteValidator = siteValidator;
    }

    // Méthode run qui est exécutée au démarrage de l'application
    @Override
    public void run(String... args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "sites.csv";

        var sites = csvSiteReader.readSites(csvPath);
        Set<Path> dossiersLus = new HashSet<>();

        // Pour chaque site valide, on appelle la méthode exportSite et on affiche le résultat de l'exportation
        for (var site : sites) {
            var erreurs = siteValidator.validate(site);
            if (!erreurs.isEmpty()) {
                System.out.printf("Invalid site: %s, Errors: %s%n", site.url(), erreurs);
                continue;
            }

            // Deux sites dans le même dossier : le second écraserait le premier
            Path dossier = Path.of(site.dossier()).toAbsolutePath().normalize();
            if (!dossiersLus.add(dossier)) {
                System.out.printf("Invalid site: %s, Errors: [Dossier déjà utilisé : %s]%n", site.url(), site.dossier());
                continue;
            }

            var result = exportService.exportSite(site);
            System.out.printf("Exported site: %s, Success: %b, Duration: %s%n",
                    result.site().url(), result.succes(), result.duree());
        }
    }

}