package hei.school.infrastructure;

import org.springframework.stereotype.Component;

import hei.school.application.GradeNotifier;
import hei.school.application.GradePublished;

@Component
public class SmsLogGradeNotifier implements GradeNotifier {

    @Override
    public void send(GradePublished event) {
        System.out.println("[SMS] " + event.phone() + " : Votre note pour « " + event.exerciseTitle()
                + " » est disponible : " + String.valueOf(event.grade()).replace('.', ',') + "/20.");
    }
}
