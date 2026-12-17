# Bilan — refactoring KILASY

## Baseline
- Branche : `clean-kilasy` (créée depuis `main`).
- Avant modification : `mvn test` => `BUILD SUCCESS`, `No tests to run` (aucun test automatisé).
- Après refactoring : `mvn test` => `BUILD SUCCESS`, **13 tests**, 0 échec, 0 erreur.

## Corrections faites (avant / après)

1. **Calcul de note/retard dupliqué (SubmissionController/CsvExport/GradeReport)**
   - Avant : 3 implémentations différentes de la pénalité/arrondi, avec divergences (CSV tronquait, autres arrondissaient).
   - Après : `GradeRules.penalizedGrade(...)` + `SubmissionWindow.daysLate/isLate(...)` (`domain/`) comme source unique ; les 3 classes délèguent.

2. **Responsabilités de notification mélangées dans `SubmissionController`**
   - Avant : le contrôleur construisait l'email, envoyait le mail, loguait le SMS et calculait la note.
   - Après : `GradeNotifications` orchestre des `GradeNotifier` ; `EmailGradeNotifier` (critique) et `SmsLogGradeNotifier` (non critique) portent les détails de canal. Le contrôleur publie un `GradePublished`.

3. **Mapping JDBC `Exercise` dupliqué + couplage controllers->SQL**
   - Avant : `ExerciseController` contenait deux RowMappers SQL identiques et du SQL d'insertion/lecture en direct.
   - Après : `ExerciseRepository` (port) + `JdbcExerciseRepository` (adaptateur, mapping unique, `windowOf`).

4. **Injection par champ**
   - Avant : `@Autowired` sur champs dans les contrôleurs/services.
   - Après : injection par constructeur explicite (`ExerciseController`, `SubmissionController`, `CsvExport`, `GradeReport`, `StudentController`, notifiers).

5. **Testabilité absente**
   - Avant : aucun test.
   - Après : tests unitaires domaine/application (`GradeRulesTest`, `SubmissionWindowTest`, `GradeNotificationsTest`) couvrant pénalité, plafond, arrondi, fenêtre minutée, et politique d'échec des notifiers.

## Ce qui a été volontairement laissé de côté
- Extraction de repositories `Student`/`Submission` (JdbcTemplate reste dans `SubmissionController`/`StudentController`/`ExerciseController` pour certaines vérifications) : refactor plus large, risque de régression sans tests d'intégration DB.
- DTOs typés pour les payloads API (actuellement `Map<String,Object>`) : changement de surface plus risqué sans tests API.
- Remplacement des `System.out.println` restants par un logger : comportement observable conservé.
- Modèle `Exercise` encore anémique (getters/setters) : contrainte de sérialisation/mapping, hors cible minimale.

## Vérification
- `mvn test` : BUILD SUCCESS (13 tests, 0 failures, 0 errors).
- Compilation : OK (Java 21, Spring Boot 4.1.1).
