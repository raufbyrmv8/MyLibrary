package az.ingress.notificationms.service.listener.impl;

import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;
import az.ingress.notificationms.service.MailService;
import az.ingress.notificationms.service.listener.CreateBookListenerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateBookListenerServiceImpl implements CreateBookListenerService {
    private final MailService mailService;
    private static final String SUBJECT = "Create New Book";
    private static final String SUBJECT_STUDENT = "New Book Available (Student Notice)";
    @Override
    public void sendEmail(CreateBookForAuthorDto dto) {
        String link = "http://localhost:8081/api/v1/book/get/" + dto.id();
        String message = "Dear " + dto.firstName() + " " + dto.lastName() + ",\n\n" +
                "Congratulations! Your new book titled \"" + dto.name() + "\" has been successfully added to our system.\n\n" +
                "Readers will now be able to discover your work.\n\n" +
                "You can view your book here: " + link + "\n\n" +
                "Wishing you continued success in your creative journey!\n" +
                "Best regards,\n" +
                "The My Library Team";
        mailService.sendMail(dto.email(), SUBJECT, message);
    }

    @Override
    public void sendEmailToStudent(CreateBookForStudentDto dto) {
        String link = "http://localhost:8081/api/v1/book/get/" + dto.id();
        String message = "Dear " + dto.name() + ",\n\n" +
                "A new book has just been added to the library by: " + dto.authorName() + " " + dto.authorSurname() + ".\n\n" +
                "You can check the details here: " + link + "\n\n" +
                "Happy reading!\n" +
                "Best regards,\n" +
                "The My Library Team";
        mailService.sendMail(dto.email(), SUBJECT_STUDENT, message);
    }
}
