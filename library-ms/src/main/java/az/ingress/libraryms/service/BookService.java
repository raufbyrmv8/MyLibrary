package az.ingress.libraryms.service;

import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;

import java.util.List;

public interface BookService {

    CreateBookResponseDto createBook(CreateBookRequestDto dto);

    List<CreateBookResponseDto> findAll();

    CreateBookResponseDto findById(long id);

    CreateBookResponseDto findBookByAuthorId(long id);

    List<CreateBookResponseDto> findBooksByAuthorId(long id);

    CreateBookResponseDto updateBook(long id, CreateBookRequestDto dto);

    void deleteBook(long id);
}
