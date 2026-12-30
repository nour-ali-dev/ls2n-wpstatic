# Interface proposée entre le backend et le moteur

## Utilisation autonome

Le fichier CSV contient une ligne par site. Les trois champs obligatoires sont l’URL source, le domaine public et le répertoire de sortie. Un nom de site facultatif facilite la lecture des résultats.

```csv
siteName,sourceUrl,publicDomain,outputDirectory
Équipe A,https://intranet.example.org/equipe-a/,equipe-a.example.org,./exports/equipe-a
```

## Demande du backend

Une proposition consiste à lancer le moteur en ligne de commande pour un seul site et à échanger des fichiers JSON. Le backend vérifie les droits et reste responsable de la base de données.

| Sens | Fichier | Contenu |
| --- | --- | --- |
| Entrée | `request.json` | Identifiants de l’export et du site, paramètres de publication, options et indicateur d’export forcé. |
| Entrée | `previous-resources.json` | Empreintes des ressources de la dernière publication réussie, par URL source. |
| Sortie | `result.json` | État, confirmation de publication, dates, statistiques et erreur éventuelle. |
| Sortie | `resources.json` | Nouvelles empreintes par URL source. |
| Sortie | `warnings.json` | Avertissements associés aux pages et ressources concernées. |
| Sortie | `events.json` | Étapes et événements utiles au suivi. |

Le journal technique `execution.log` sert au diagnostic. Le backend ne remplace les empreintes de référence qu’après confirmation de la publication. Une ressource inaccessible pendant le téléchargement ne suffit pas à conclure qu’elle a été supprimée.

## Points à valider

- Confirmer les noms de champs, les unités et les codes de sortie avec un exemple commun de réussite et un exemple d’échec.
- Faire correspondre les résultats du moteur au [modèle de données](../database/README.md). La correspondance proposée est `SUCCESS → SUCCEEDED`, `UNCHANGED → SKIPPED` et `FAILED → FAILED`.
- Définir comment signaler une publication dont le résultat est absent ou illisible.
