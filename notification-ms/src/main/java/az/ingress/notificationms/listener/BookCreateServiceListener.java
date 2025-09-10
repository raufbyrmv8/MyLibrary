package az.ingress.notificationms.listener;

import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;
import az.ingress.notificationms.service.listener.CreateBookListenerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookCreateServiceListener {
    private final CreateBookListenerService createBookListenerService;

    @RetryableTopic(
            attempts = "3",
            autoCreateTopics = "true",
            backoff = @Backoff(delay = 1000L, multiplier = 3),
            dltTopicSuffix = "MY_DLT",
            retryTopicSuffix = "MY_RETRY",
            autoStartDltHandler = "true"
    )
    @KafkaListener(topics = "create-book", groupId = "create-book-notification",containerFactory = "kafkaListenerContainerFactoryForCreateBook")
    public void listenCreateBook(CreateBookForAuthorDto dto){
        log.info("Create book event received: {}", dto);
        createBookListenerService.sendEmail(dto);
    }

    @RetryableTopic(
            attempts = "3",
            autoCreateTopics = "true",
            backoff = @Backoff(delay = 1000L, multiplier = 3),
            dltTopicSuffix = "MY_DLT",
            retryTopicSuffix = "MY_RETRY",
            autoStartDltHandler = "true"
    )
    @KafkaListener(topics = "create-book-student", groupId = "create-book-notification",containerFactory = "kafkaListenerContainerFactoryForCreateBookToStudent")
    public void listenCreateBookToStudent(CreateBookForStudentDto dto){
        log.info("Create book event received: {}", dto);
        createBookListenerService.sendEmailToStudent(dto);
    }
}
