package az.ingress.libraryms.mapper;

import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Library;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface BookMapper {

    @Mapping(target = "createBookId", source = "id")
    @Mapping(target = "bookName", source = "name")
    @Mapping(target = "authorName",
            expression = "java(book.getAuthor().getFirstName() + \" \" + book.getAuthor().getLastName())")
    @Mapping(target = "libraryNames", source = "libraries")
    CreateBookResponseDto toDto(Book book);

    default java.util.Set<String> mapLibraries(Set<Library> libs) {
        if (libs == null) return java.util.Set.of();
        return libs.stream().map(Library::getName).collect(java.util.stream.Collectors.toSet());
    }
}
