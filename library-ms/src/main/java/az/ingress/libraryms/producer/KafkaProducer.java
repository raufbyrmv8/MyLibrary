package az.ingress.libraryms.producer;

import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<String, CreateBookForAuthorDto> bookCreateDtoKafkaTemplate;
    private final KafkaTemplate<String, CreateBookForStudentDto> bookCreateStudentDtoKafkaTemplate;

    public void sendNewCreateBookToAuthor(String topic, CreateBookForAuthorDto createBookForAuthorDto) {
        bookCreateDtoKafkaTemplate.send(topic, createBookForAuthorDto);
    }
    public void sendNewCreateBookToStudent(String topic, CreateBookForStudentDto createBookForStudentDto) {
        bookCreateStudentDtoKafkaTemplate.send(topic, createBookForStudentDto);
    }
}
