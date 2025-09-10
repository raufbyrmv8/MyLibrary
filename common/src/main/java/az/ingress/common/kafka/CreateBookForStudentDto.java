package az.ingress.common.kafka;

public record CreateBookForStudentDto(String email, String name, String authorName, String authorSurname, Long id) {
}
