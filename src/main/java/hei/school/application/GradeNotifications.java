package hei.school.application;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Orchestre l'envoi d'une note publiée sur tous les canaux.
 * La note est déjà persistée : un canal non critique ne doit jamais annuler la correction.
 */
@Service
public class GradeNotifications {

    private static final Logger log = LoggerFactory.getLogger(GradeNotifications.class);

    private final List<GradeNotifier> notifiers;

    public GradeNotifications(List<GradeNotifier> notifiers) {
        this.notifiers = notifiers;
    }

    public void publish(GradePublished event) {
        for (GradeNotifier notifier : notifiers) {
            try {
                notifier.send(event);
            } catch (RuntimeException e) {
                if (notifier.isCritical()) {
                    throw e;
                }
                log.warn("Notification {} échouée pour {}: {}",
                        notifier.getClass().getSimpleName(), event.email(), e.getMessage());
            }
        }
    }
}
