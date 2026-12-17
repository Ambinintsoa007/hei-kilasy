package hei.school.application;

/** Événement métier : une note a été publiée pour un étudiant. */
public record GradePublished(String studentName, String email, String phone,
                             String exerciseTitle, double grade, String feedback) {
}
