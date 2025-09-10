package az.ingress.libraryms.model.dto;

import java.util.Set;

public record CreateStudentResponseDto(
        Long createStudentId,
        String name,
        String email,
        Set<String> bookName,
        Set<String> authorName
) {
}
