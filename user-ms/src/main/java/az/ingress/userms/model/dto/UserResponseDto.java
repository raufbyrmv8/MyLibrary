package az.ingress.userms.model.dto;

public record UserResponseDto(Long id,
                              String name,
                              String surname,
                              String email) {
}
