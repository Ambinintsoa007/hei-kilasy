# Réponses — compréhension (KILASY)

## Constat
J'ai cherché les questions de compréhension demandées par le module dans le dépôt :
- `README.md` (racine) : contient la description du produit, la stack, les endpoints et les règles métier, mais **aucune question de compréhension**.
- Aucun dossier `docs/`, aucun fichier de consignes/leçon/sujet (`*question*`, `*consigne*`, `*lecon*`, `*lesson*`, `*sujet*`) dans l'arbre du dépôt.
- Le dépôt de référence cloné (`https://github.com/hei-ryan/hei-kilasy`, branche `main`, tag `naive-c3`) présente le même contenu.

Je ne peux donc pas inventer les questions du module. **Éléments manquants à fournir** :
1. L'énoncé exact des questions de compréhension (texte ou lien/chemin dans le support de cours).
2. Le cas échéant, le numéro de la séance/cours correspondant (C1/C2/C3) attendu pour les réponses.

## Ce que je peux répondre à partir du code réel (en attente des questions officielles)
- **Règle de note** : la note est calculée sur 20 à partir des points bruts (`raw_points / max_points * 20`), puis pénalisée de 10 % par jour de retard entamé, plafonnée à 50 % (`GradeRules.penalizedGrade`, `src/main/java/hei/school/domain/GradeRules.java`). La fenêtre de soumission (`SubmissionWindow`, `src/main/java/hei/school/domain/SubmissionWindow.java`) détermine le retard (`daysLate`) à partir de la fin du jour d'échéance.
- **Soumission** : `SubmissionController.submit` (`src/main/java/hei/school/SubmissionController.java`) vérifie l'existence exercice/étudiant, l'unicité (une soumission par exercice/étudiant), la présence de contenu ou d'une URL GitHub, le démarrage préalable pour un exercice minuté, puis enregistre la soumission et indique si elle est en retard.
- **Notification** : `GradeNotifications.publish` (`src/main/java/hei/school/application/GradeNotifications.java`) envoie l'événement `GradePublished` à tous les `GradeNotifier`. L'échec d'un canal non critique est journalisé sans annuler la note ; un canal critique propage l'erreur (`EmailGradeNotifier` est critique, `SmsLogGradeNotifier` ne l'est pas).
- **Persistance exercices** : `ExerciseRepository` (port) / `JdbcExerciseRepository` (adaptateur JDBC) isole le mapping SQL des exercices.

Merci de me transmettre les questions exactes : je complèterai ce fichier avec une réponse courte et précise par question, en citant les classes/fichiers concernés.
