package az.ingress.libraryms.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LibraryRequestDto {
    @NotBlank(message = "Library name cannot be blank")
    @NotNull(message = "Library name is required")
    String name;
}
