package az.ingress.libraryms.model.dto;

import az.ingress.libraryms.model.entity.Author;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LibraryResponseDto {
    String name;
    Long id;
    Set<AuthorCreateResponseDto>authorCreateResponses;
}
