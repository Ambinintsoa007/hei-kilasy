package hei.school.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fenêtre de soumission d'un exercice : échéance calendaire optionnelle (valable jusqu'à la fin du jour),
 * durée limitée optionnelle en minutes à partir du démarrage, ou les deux.
 * Centralise les règles temporelles au lieu de les dupliquer.
 */
public record SubmissionWindow(LocalDate deadline, Integer durationMinutes) {

    private static final long MINUTES_PER_DAY = 24 * 60;

    public SubmissionWindow {
        if (deadline == null && durationMinutes == null) {
            throw new IllegalArgumentException("Une échéance, une durée, ou les deux sont obligatoires");
        }
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
    }

    public static SubmissionWindow of(LocalDate deadline, Integer durationMinutes) {
        return new SubmissionWindow(deadline, durationMinutes);
    }

    public boolean hasDeadline() {
        return deadline != null;
    }

    public boolean isTimed() {
        return durationMinutes != null;
    }

    /** Nombre de jours calendaires entamés après la fin du jour d'échéance (0 si à temps ou sans échéance). */
    public long daysLate(LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        long minutesLate = Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        if (minutesLate <= 0) {
            return 0;
        }
        return (minutesLate + MINUTES_PER_DAY - 1) / MINUTES_PER_DAY;
    }

    public boolean isLate(LocalDateTime submittedAt) {
        return daysLate(submittedAt) > 0;
    }

    public boolean isTimeOver(LocalDateTime startedAt, LocalDateTime now) {
        return durationMinutes != null && now.isAfter(startedAt.plusMinutes(durationMinutes));
    }

    public LocalDateTime endsAt(LocalDateTime startedAt) {
        if (durationMinutes == null) {
            throw new IllegalStateException("L'exercice n'est pas minuté");
        }
        return startedAt.plusMinutes(durationMinutes);
    }
}
