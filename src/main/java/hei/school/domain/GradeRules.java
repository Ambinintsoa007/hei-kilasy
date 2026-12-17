package hei.school.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Règles métier de calcul de note : unique source de vérité.
 * Java pur (sans Spring/SQL) pour être testable unitairement.
 */
public final class GradeRules {

    private static final BigDecimal GRADE_SCALE = new BigDecimal("20");
    private static final BigDecimal PENALTY_PER_DAY = new BigDecimal("0.10");
    private static final BigDecimal MAX_PENALTY = new BigDecimal("0.50");

    private GradeRules() {
    }

    /** Pénalité de retard : -10 % par jour entamé, plafonnée à -50 %. */
    public static BigDecimal penaltyRate(long daysLate) {
        if (daysLate <= 0) {
            return BigDecimal.ZERO;
        }
        return PENALTY_PER_DAY.multiply(BigDecimal.valueOf(daysLate)).min(MAX_PENALTY);
    }

    /** Note sur 20 après pénalité, arrondie une seule fois (half up) à 1 décimale. */
    public static BigDecimal penalizedGrade(BigDecimal rawPoints, BigDecimal maxPoints,
                                            SubmissionWindow window, LocalDateTime submittedAt) {
        BigDecimal kept = BigDecimal.ONE.subtract(penaltyRate(window.daysLate(submittedAt)));
        return rawPoints.multiply(GRADE_SCALE).multiply(kept).divide(maxPoints, 1, RoundingMode.HALF_UP);
    }
}
