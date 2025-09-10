package az.ingress.common.kafka;

public record CreateBookForAuthorDto(String email, String name, String firstName, String lastName, Long id) {
}
