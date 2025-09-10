package az.ingress.libraryms.model.dto;
import az.ingress.libraryms.model.enums.Genre;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;

public record CreateBookRequestDto(
        @NotNull String bookName,
        @NotNull  @DecimalMin("0.00") BigDecimal price,
        @NotNull Genre genre,
        @NotNull Long authorIds,
        @NotNull Set<Long> libraryIds) {
}
