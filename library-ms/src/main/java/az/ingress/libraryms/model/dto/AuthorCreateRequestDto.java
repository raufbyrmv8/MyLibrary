package az.ingress.libraryms.model.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record AuthorCreateRequestDto(@NotNull String firstName, @NotNull String lastName, @NotNull String email, @NotNull String age, @NotNull String nationality, @NotNull Set<Long> libraryIds) {
}
