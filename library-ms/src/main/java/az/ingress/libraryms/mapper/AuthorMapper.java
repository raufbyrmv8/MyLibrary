package az.ingress.libraryms.mapper;

import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Library;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    @Mapping(target = "createAuthorId", source = "id")
    @Mapping(target = "libraries", source = "library")
    AuthorCreateResponseDto toDto(Author author);

    List<AuthorCreateResponseDto> toDtoList(List<Author> authors);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "library", source = "libraryIds")
    Author toEntity(AuthorCreateRequestDto dto);

    default Set<String> mapLibraries(Set<Library> libs) {
        if (libs == null || libs.isEmpty()) return Set.of();
        return libs.stream()
                .map(Library::getName)
                .collect(Collectors.toSet());
    }
    default Set<Library> mapLibraryIds(Set<Long> ids) {
        return Collections.emptySet();
    }
}
