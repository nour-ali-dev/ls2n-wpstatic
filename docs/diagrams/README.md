# Diagrammes UML

[Retour à la présentation du projet](../../README.md)

## Ajouter ou modifier un diagramme

Placez le fichier SVG et sa source éditable dans ce dossier.

Pour présenter un diagramme, copiez le modèle ci-dessous dans la section
correspondante. Remplacez les textes entre crochets et le nom du fichier.
Supprimez les rubriques qui ne s’appliquent pas.

### Modèle à copier

```markdown
#### [Titre du diagramme]

**Description**  
[Décrivez l’objectif du diagramme.]

**Préconditions**  
[Indiquez les conditions nécessaires au démarrage du scénario.]

**Résultats attendus**  
[Décrivez les résultats en cas de succès et d’échec.]

**Hypothèses**  
[Précisez les hypothèses et les choix de conception.]

![Description du diagramme](NOM-DU-FICHIER.svg)

[Source éditable](NOM-DU-FICHIER-SOURCE)
```

## Diagrammes de cas d’utilisation


## Diagrammes de séquence

### Séquences de haut niveau

#### Configuration d’un site et de sa publication

**Objectif** — Enregistrer l’URL source, le répertoire de destination, le domaine public et l’éditeur responsable.

**Précondition** — L’administrateur est connecté.

**Résultats** — La configuration est enregistrée, ou l’outil signale une erreur de validation ou d’enregistrement.

**Hypothèse du scénario** — L’administrateur ajoute directement le site. Le parcours de demande d’ajout par un éditeur reste à confirmer.


![Configuration d’un site et de sa publication, avec succès et échecs](configuration-site-haut-niveau.svg) 

#### Configuration de la planification

**Objectif** — Définir ou modifier les horaires et la fréquence des exports automatiques.

**Précondition** — L’administrateur est connecté et le site est enregistré.

**État** — Scénario à préciser et diagramme à construire. La portée de la planification, commune ou propre à chaque site, reste à confirmer.

![Configuration de la planification des exports](configuration-planification-haut-niveau.svg) -->

#### Export manuel

**Objectif** — Permettre à un éditeur de demander la publication d’une nouvelle copie statique de son site.

**Préconditions** — L’éditeur est connecté, dispose des droits sur le site et le site est configuré.

**Déroulement** — L’outil accepte la demande, récupère le contenu, génère la copie et la publie. L’éditeur peut consulter le résultat après le traitement en arrière-plan.

**Échecs pris en compte** — Récupération, génération ou publication. Le résultat et son motif sont enregistrés. La dernière version publiée doit rester disponible.

![Export manuel, avec succès et échecs](export-manuel-haut-niveau.svg)

#### Export planifié

**Objectif** — Actualiser automatiquement la copie publique à l’échéance configurée.

**Préconditions** — Le site et sa planification sont configurés.

**Déroulement** — L’échéance déclenche le même processus de récupération, génération et publication que l’export manuel. Le résultat est enregistré pour consultation ultérieure.

**Échecs pris en compte** — Récupération, génération ou publication, avec maintien de la dernière version publiée.

![Export planifié, avec succès et échecs](export-planifie-haut-niveau.svg)

### Séquences détaillées



## Diagramme de classes


## Schéma de la base de données

