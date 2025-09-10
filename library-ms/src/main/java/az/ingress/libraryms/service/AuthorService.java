package az.ingress.libraryms.service;

import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;

import java.util.List;

public interface AuthorService {
    AuthorCreateResponseDto createAuthor(AuthorCreateRequestDto authorCreateRequestDto);
    AuthorCreateResponseDto findById(long id);
    List<AuthorCreateResponseDto> findAll();
    AuthorCreateResponseDto updateAuthor(long id,AuthorCreateRequestDto authorCreateRequestDto);
    AuthorCreateResponseDto findAuthorByName(String name);
    void deleteAuthor(long id);
}
