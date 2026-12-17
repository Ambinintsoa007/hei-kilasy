# Diagnostic — KILASY (branche `clean-kilasy`)

État initial (baseline) : `mvn test` => `BUILD SUCCESS`, mais **0 test** (`No tests to run`). Le comportement n'était protégé par aucun test automatisé.

## Priorité 1 — Logique métier dupliquée (cohésion faible + coût de changement élevé)

1. **Calcul de note / retard dupliqué en 3 endroits** (violation DRY, risque d'incohérence fonctionnelle).
   - `SubmissionController.grade/get` (`src/main/java/hei/school/SubmissionController.java`) : recalculait pénalité/note en `double`.
   - `CsvExport.export` (`src/main/java/hei/school/CsvExport.java`) : recalculait pénalité/note avec arrondi `Math.floor`.
   - `GradeReport.build` (`src/main/java/hei/school/GradeReport.java`) : recalculait pénalité/note en `BigDecimal` avec formule légèrement différente.
   - **Coût du prochain changement** : élevé. Changer la règle (plafond, pas de pénalité, arrondi) obligeait à modifier 3 classes et risquait des divergences (déjà visible : CSV tronquait, les autres arrondissaient). 
   - **Correction** : extraction de `GradeRules` (calcul) et `SubmissionWindow` (règle temporelle) dans `domain/` ; tous les appelants délèguent.

2. **`SubmissionController` avait trop de responsabilités** (« et ») : validation HTTP, accès SQL (exercice/étudiant/soumission), règle de fenêtre temporelle, calcul de note, composition/formatage email, envoi email, log SMS.
   - **Coût** : élevé. Ajouter un canal (WhatsApp) ou changer le calcul impactait la même classe ; impossible à tester sans Spring/DB/mail.
   - **Correction** : calcul -> `GradeRules`/`SubmissionWindow`; notification -> port `GradeNotifier` + `GradeNotifications` + adaptateurs `EmailGradeNotifier`/`SmsLogGradeNotifier`. Le contrôleur garde l'orchestration HTTP/persistance de soumission (reste améliorable, voir "laissé de côté").

## Priorité 2 — Couplage fort / duplication d'accès données

3. **Mapping JDBC `Exercise` dupliqué** dans `ExerciseController.list()` et `ExerciseController.get()` (même RowMapper copié-collé).
   - **Coût** : moyen. Ajouter une colonne exercice obligeait à modifier plusieurs blocs.
   - **Correction** : `ExerciseRepository` (port) + `JdbcExerciseRepository` (adaptateur, mapping unique). `ExerciseController` dépend du port.

4. **Construction de la fenêtre temporelle dispersée** (`deadline == null ? null : ((Date) row.get("deadline")).toLocalDate()` répété, connaissance du schéma SQL dans plusieurs classes).
   - **Coût** : moyen/élevé à chaque évolution du modèle temps.
   - **Correction** : `JdbcExerciseRepository.windowOf(row)` centralise la lecture `deadline/duration_minutes` ; `Exercise.window()` expose la notion métier.

5. **Injection par champ (`@Autowired`)** sur contrôleurs/services.
   - **Coût** : moyen. Dépendances cachées, tests/substitution plus difficiles.
   - **Correction** : injection par constructeur sur `ExerciseController`, `SubmissionController`, `CsvExport`, `GradeReport`, `StudentController`, adaptateurs.

## Priorité 3 — Loi de Déméter / encapsulation

6. **Chaînes/traversées de structure** : les contrôleurs manipulaient les détails de lignes SQL (`Map<String,Object>`, casts `Timestamp`/`Date`/`BigDecimal`) et la formule de retard. 
   - **Correction partielle** : les règles temps/note sont demandées à `SubmissionWindow`/`GradeRules` (`window.isLate(...)`, `GradeRules.penalizedGrade(...)`) au lieu de recalculer via les détails. Le code d'accès SQL reste orienté lignes JDBC (limite assumée, pas d'ORM ajouté).

## Priorité 4 — Ouvert/fermé

7. **Notification figée en code** : ajout SMS impliquait de modifier `SubmissionController.grade()` (bloc email + bloc SMS en dur).
   - **Coût** : moyen. Chaque nouveau canal modifiait la méthode de correction.
   - **Correction** : `GradeNotifier` (port) + `GradeNotifications` qui itère sur les notifiers Spring. Ajouter un canal = ajouter un composant, sans modifier le contrôleur (OCP). *Justification de l'abstraction* : 2 implémentations réelles (`EmailGradeNotifier`, `SmsLogGradeNotifier`) et besoin de test de la politique d'échec.

## Priorité 5 — Héritage / excès d'abstraction

8. **Héritage** : aucun héritage métier problématique détecté (seulement `SpringBootApplication`). Aucune action.
9. **Abstractions existantes** : aucune interface à implémentation unique inutile dans l'état initial. Les interfaces ajoutées (`ExerciseRepository`, `GradeNotifier`) sont justifiées (voir point 7 et tests/mapping isolé).

## Points volontairement laissés de côté (coût > bénéfice immédiat)

- **`JdbcTemplate` encore présent dans les contrôleurs** (`SubmissionController`, `StudentController`, `ExerciseController` pour la vérification étudiant) : nécessite des repositories `Student/Submission` dédiés. Refactor plus large, risque de régression sans tests d'intégration DB ; la règle métier la plus fragile (note/retard/notification) a été isolée en priorité.
- **Modèle anémique `Exercise` (getters/setters)** : conservé car utilisé par la sérialisation JSON et le mapping JDBC existant ; le rendre riche demanderait une refonte du mapping API.
- **Validation/DTOs** : les corps de requête sont des `Map<String,Object>` non typés. Amélioration utile mais hors du cœur du module "clean code" ciblé ici et risquée sans tests API.
- **`System.out.println`** dans certains chemins (création exercice, notifier email/sms) : conservé pour ne pas changer le comportement observable ; un passage à un logger serait un changement mineur mais non demandé.
- **Duplication de la requête de détail soumission** (SQL similaire dans `get` et `grade`) : pourrait être extraite, mais la correction principale (calcul) est faite.

## Décision ambiguë notée
- **Port `ExerciseRepository` avec `windowOf` statique dans l'adaptateur JDBC** : compromis simple pour centraliser le mapping fenêtre sans créer un mapper/repository supplémentaire pour les lignes de jointure. Option plus "pure" (repository retournant des objets domaine complets pour soumission/export) serait plus lourde ; option retenue = plus petite, coût du prochain changement réduit pour la règle de temps.
