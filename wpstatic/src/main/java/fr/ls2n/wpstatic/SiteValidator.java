package fr.ls2n.wpstatic;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class SiteValidator {

    private static final Pattern DOMAINE_PATTERN = Pattern.compile("[A-Za-z0-9.-]+");

    public List<String> validate(Site site) {
        List<String> erreurs = new ArrayList<>();

        if (site == null) {
            erreurs.add("Le site est obligatoire.");
            return erreurs;
        }

        validerUrl(site.url(), erreurs);
        validerDomaine(site.Domaine(), erreurs);
        validerDossier(site.dossier(), erreurs);

        return erreurs;
    }

    private void validerUrl(String url, List<String> erreurs) {
        if (estVide(url)) {
            erreurs.add("L'URL ne doit pas être vide.");
            return;
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            erreurs.add("L'URL doit commencer par http:// ou https://.");
            return;
        }

        try {
            URI uri = new URI(url);
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                erreurs.add("L'URL doit contenir un hôte valide.");
            }
        } catch (URISyntaxException e) {
            erreurs.add("L'URL est mal formée.");
        }
    }

    private void validerDomaine(String domaine, List<String> erreurs) {
        if (estVide(domaine)) {
            erreurs.add("Le domaine ne doit pas être vide.");
        } else if (!DOMAINE_PATTERN.matcher(domaine).matches()) {
            erreurs.add("Le domaine ne doit contenir que des lettres, chiffres, points et tirets.");
        }
    }

    private void validerDossier(String dossier, List<String> erreurs) {
        if (estVide(dossier)) {
            erreurs.add("Le dossier ne doit pas être vide.");
            return;
        }

        try {
            Path parent = Path.of(dossier).toAbsolutePath();
            while (parent != null && !Files.exists(parent)) {
                parent = parent.getParent();
            }

            if (parent == null || !Files.isDirectory(parent) || !Files.isWritable(parent)) {
                erreurs.add("Le dossier doit être accessible en écriture.");
            }
        } catch (InvalidPathException e) {
            erreurs.add("Le chemin du dossier est invalide.");
        }
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
