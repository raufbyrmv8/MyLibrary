package az.ingress.libraryms.mapper;

import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface StudentMapper {
    @Mapping(target = "createStudentId", source = "id")
    @Mapping(target = "bookName", expression = "java(mapBooks(student.getBookSet()))")
    @Mapping(target = "authorName", expression = "java(mapAuthors(student.getAuthors()))")
    CreateStudentResponseDto toDto(Student student);


    @Mapping(target = "bookSet", ignore = true)
    @Mapping(target = "authors", ignore = true)
    Student toStudent(CreateStudentRequestDto dto);

    default Set<String> mapBooks(Set<Book>books){
        if (books == null) return Set.of();
        return books.stream()
                .map(Book::getName)
                .collect(Collectors.toSet());
    }

    default Set<String> mapAuthors(Set<Author>authors){
        if (authors == null) return Set.of();
        return authors.stream()
                .map(author -> author.getFirstName() + " " + author.getLastName())
                .collect(Collectors.toSet());
    }
}
