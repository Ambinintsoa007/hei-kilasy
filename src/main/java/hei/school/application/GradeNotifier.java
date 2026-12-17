package hei.school.application;

/** Port : un canal de notification de note publiée. */
public interface GradeNotifier {

    void send(GradePublished event);

    /** Si true, une panne de ce canal remonte à l'appelant. Sinon elle est journalisée et ignorée. */
    default boolean isCritical() {
        return false;
    }
}
