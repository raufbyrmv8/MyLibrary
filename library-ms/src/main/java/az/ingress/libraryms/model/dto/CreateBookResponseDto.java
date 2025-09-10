package az.ingress.libraryms.model.dto;

import az.ingress.libraryms.model.enums.Genre;

import java.math.BigDecimal;
import java.util.Set;

public record CreateBookResponseDto(
        Long createBookId,
        String bookName,
        BigDecimal price,
        Genre genre,
        String authorName,
        Set<String> libraryNames) {
}
