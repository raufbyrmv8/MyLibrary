package az.ingress.libraryms.service.impl;

import az.ingress.libraryms.exception.NotFoundException;
import az.ingress.libraryms.mapper.AuthorMapper;
import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Library;
import az.ingress.libraryms.model.enums.Exceptions;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.LibraryRepository;
import az.ingress.libraryms.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {
    private final AuthorRepository authorRepository;
    private final LibraryRepository libraryRepository;
    private final AuthorMapper authorMapper;
    @Override
    public AuthorCreateResponseDto createAuthor(AuthorCreateRequestDto authorCreateRequestDto) {
        Set<Library> libraries =libraryRepository.findAllById(authorCreateRequestDto.libraryIds()).stream().collect(Collectors.toSet());
        log.info("libraries : {}", libraries);
        Author newAuthor = Author
                .builder()
                .firstName(authorCreateRequestDto.firstName())
                .lastName(authorCreateRequestDto.lastName())
                .email(authorCreateRequestDto.email())
                .age(authorCreateRequestDto.age())
                .nationality(authorCreateRequestDto.nationality())
                .library(libraries)
                .build();
        Author saveAuthor = authorRepository.save(newAuthor);

        return authorMapper.toDto(saveAuthor);
    }

    @Override
    public AuthorCreateResponseDto findById(long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, id));
        return authorMapper.toDto(author);
    }

    @Override
    public List<AuthorCreateResponseDto> findAll() {
        List<Author> author = authorRepository.findAllWithLibraries();
        return author.stream()
                .map(authorMapper::toDto).toList();
    }

    @Override
    public AuthorCreateResponseDto updateAuthor(long id,AuthorCreateRequestDto authorCreateRequestDto) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        author.setFirstName(authorCreateRequestDto.firstName());
        author.setLastName(authorCreateRequestDto.lastName());
        author.setEmail(authorCreateRequestDto.email());
        author.setAge(authorCreateRequestDto.age());
        author.setNationality(authorCreateRequestDto.nationality());

        if (authorCreateRequestDto.libraryIds() != null){
            Set<Library>libraries = new HashSet<>(libraryRepository.findAllById(authorCreateRequestDto.libraryIds()));

            if(libraries.size() != authorCreateRequestDto.libraryIds().size()){
                Set<Long> foundIds = libraries.stream().map(Library::getId).collect(Collectors.toSet());
                Set<Long>missing =  new HashSet<>(authorCreateRequestDto.libraryIds());
                missing.removeAll(foundIds);
                throw new NotFoundException(Exceptions.NOT_FOUND, "Libraries not found: " + missing);
            }

            author.getLibrary().clear();
            author.getLibrary().addAll(libraries);
        }
        Author saved = authorRepository.save(author);
        return authorMapper.toDto(saved);
    }

    @Override
    public AuthorCreateResponseDto findAuthorByName(String name) {
        Author author = authorRepository.findAuthorByFirstName(name)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,  name));
        return authorMapper.toDto(author);
    }

    @Override
    public void deleteAuthor(long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        authorRepository.delete(author);
    }
}
