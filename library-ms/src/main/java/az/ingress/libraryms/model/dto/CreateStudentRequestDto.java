package az.ingress.libraryms.model.dto;

import java.util.Set;

public record CreateStudentRequestDto(String name, String email, String age, Set<Long> bookIds, Set<Long>authorIds) {
}
