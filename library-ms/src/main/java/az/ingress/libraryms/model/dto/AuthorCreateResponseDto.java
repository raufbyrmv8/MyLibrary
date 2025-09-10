package az.ingress.libraryms.model.dto;

import java.util.Set;

public record AuthorCreateResponseDto(Long createAuthorId, String firstName, String lastName, Set<String> libraries) {
}
