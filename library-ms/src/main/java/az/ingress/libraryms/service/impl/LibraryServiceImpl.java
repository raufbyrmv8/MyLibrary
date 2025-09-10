package az.ingress.libraryms.service.impl;

import az.ingress.libraryms.exception.NotFoundException;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.dto.LibraryRequestDto;
import az.ingress.libraryms.model.dto.LibraryResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Library;
import az.ingress.libraryms.model.enums.Exceptions;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.LibraryRepository;
import az.ingress.libraryms.service.LibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LibraryServiceImpl implements LibraryService {
    private final LibraryRepository libraryRepository;
    private final AuthorRepository authorRepository;
    private final ModelMapper modelMapper;
    @Override
    public LibraryResponseDto createLibrary(LibraryRequestDto libraryRequestDto) {
        Library library = modelMapper.map(libraryRequestDto,Library.class);
        Library libraryNew = libraryRepository.save(library);
        return LibraryResponseDto.builder()
                .name(library.getName())
                .id(libraryNew.getId())
                .build();
    }

    @Override
    public LibraryResponseDto findById(long id) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, id + " library"));
        return modelMapper.map(library, LibraryResponseDto.class);
    }

    @Override
    public List<LibraryResponseDto> findLibraryByAuthorName(String firstName) {
        Author author = authorRepository.findAuthorByFirstName(firstName)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, firstName));
        Library library = libraryRepository.findByName(author.getLibrary().stream().iterator().next().getName())
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, author.getLibrary().iterator().next().getName()));
        AuthorCreateResponseDto authorDto = new AuthorCreateResponseDto(author.getId(), author.getFirstName(),author.getLastName(), Collections.singleton(author.getLibrary().iterator().next().getName()));
        LibraryResponseDto libraryResponseDto = modelMapper.map(library,LibraryResponseDto.class);
        return List.of(
                LibraryResponseDto
                        .builder()
                        .id(libraryResponseDto.getId())
                        .name(libraryResponseDto.getName())
                        .authorCreateResponses(Set.of(authorDto))
                        .build()
        );
    }

    @Override
    public List<LibraryResponseDto> findAll() {
        List<Library> libraries = libraryRepository.findAll();
        return libraries.stream().map(library -> modelMapper.map(library,LibraryResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public LibraryResponseDto findLibraryByName(String name) {
        Library library = libraryRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,name + " library"));
        return modelMapper.map(library,LibraryResponseDto.class);
    }

    @Override
    public LibraryResponseDto updateLibrary(long id, LibraryRequestDto libraryRequestDto) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() ->  new NotFoundException(Exceptions.NOT_FOUND, id + " library"));
        library.setName(libraryRequestDto.getName());
        Library updateLibraryName = libraryRepository.save(library);
        return modelMapper.map(updateLibraryName,LibraryResponseDto.class);
    }

    @Override
    public void deleteLibrary(long id) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, id + " library"));
        libraryRepository.delete(library);
    }
}
