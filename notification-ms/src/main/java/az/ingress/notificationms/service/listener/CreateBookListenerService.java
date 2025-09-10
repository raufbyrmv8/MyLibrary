package az.ingress.notificationms.service.listener;

import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;

public interface CreateBookListenerService {
    void sendEmail(CreateBookForAuthorDto dto);
    void sendEmailToStudent(CreateBookForStudentDto dto);
}
