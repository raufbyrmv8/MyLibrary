package az.ingress.libraryms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.libraryms.mapper.AuthorMapper;
import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Library;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.LibraryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorServiceImplTest {
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private LibraryRepository libraryRepository;
    @Mock
    private AuthorMapper authorMapper;
    @InjectMocks
    private AuthorServiceImpl authorService;
    @Captor
    private ArgumentCaptor<Author> authorCaptor;
    private AuthorCreateRequestDto request;
    private Set<Library> libraries;
    private Author savedAuthor;
    private AuthorCreateResponseDto responseDto;

    @BeforeEach
    void setUp() {
        request = new AuthorCreateRequestDto(
                "Robin",
                "Sharma",
                "robin@robinsharma.com",
                "41",
                "Canada",
                Set.of(10L, 20L, 30L)
        );
        Library lib1 = mock(Library.class);
        when(lib1.getId()).thenReturn(10L);

        Library lib2 = mock(Library.class);
        when(lib2.getId()).thenReturn(20L);

        Library lib3 = mock(Library.class);
        when(lib3.getId()).thenReturn(30L);
        this.libraries = Set.of(lib1, lib2, lib3);

        savedAuthor = Author.builder()
                .id(1L)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .age(request.age())
                .nationality(request.nationality())
                .library(new HashSet<>(libraries))
                .build();

        responseDto = new AuthorCreateResponseDto(
                savedAuthor.getId(),
                savedAuthor.getFirstName(),
                savedAuthor.getLastName(),
                libraries.stream()
                        .map(lib -> String.valueOf(lib.getId()))
                        .collect(Collectors.toSet())
        );
    }

    @Test
    void createAuthor() {
        when(libraryRepository.findAllById(request.libraryIds()))
                .thenReturn(new ArrayList<>(libraries));
        when(authorRepository.save(any(Author.class))).thenReturn(savedAuthor);
        when(authorMapper.toDto(savedAuthor)).thenReturn(responseDto);

        var result = authorService.createAuthor(request);

        verify(authorRepository).save(authorCaptor.capture());
        Author toSave = authorCaptor.getValue();

        assertThat(toSave.getId()).isNull();
        assertThat(toSave.getFirstName()).isEqualTo(request.firstName());
        assertThat(toSave.getLastName()).isEqualTo(request.lastName());
        assertThat(toSave.getEmail()).isEqualTo(request.email());
        assertThat(toSave.getAge()).isEqualTo(request.age());
        assertThat(toSave.getNationality()).isEqualTo(request.nationality());
        assertThat(toSave.getLibrary()).containsExactlyInAnyOrderElementsOf(libraries);

        assertThat(result).isEqualTo(responseDto);

        verify(libraryRepository).findAllById(request.libraryIds());
        verify(authorRepository).save(any(Author.class));
        verify(authorMapper).toDto(savedAuthor);
        verifyNoMoreInteractions(libraryRepository, authorRepository, authorMapper);

    }

    @Test
    void findById() {
        when(authorRepository.findById(anyLong())).thenReturn(Optional.of(savedAuthor));
        when(authorMapper.toDto(savedAuthor)).thenReturn(responseDto);
        var result = Optional.ofNullable(authorService.findById(1l));
        assertThat(result.get().firstName()).isEqualTo(responseDto.firstName());
        verify(authorRepository,times(1)).findById(anyLong());
        verify(authorMapper).toDto(savedAuthor);
    }

    @Test
    void whenUserNotFound_throws_NOT_FOUND(){
        when(authorRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authorService.findById(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void findAll() {
        when(authorRepository.findAllWithLibraries()).thenReturn(List.of(savedAuthor));
        when(authorMapper.toDto(savedAuthor)).thenReturn(responseDto);
        List<AuthorCreateResponseDto> responseDtoList = authorService.findAll();
        assertThat(responseDtoList.getFirst().firstName()).isEqualTo(savedAuthor.getFirstName());
        verify(authorRepository,times(1)).findAllWithLibraries();
        verify(authorMapper,times(1)).toDto(savedAuthor);
    }

    @Test
    void updateAuthor() {
        long id = 99L;
        when(authorRepository.findById(anyLong())).thenReturn(Optional.of(savedAuthor));
        when(libraryRepository.findAllById(request.libraryIds()))
                .thenReturn(new ArrayList<>(libraries));
        when(authorRepository.save(any(Author.class))).thenReturn(savedAuthor);

        when(authorMapper.toDto(any(Author.class))).thenReturn(responseDto);

        var result = authorService.updateAuthor(id,request);

        assertThat(result.firstName()).isEqualTo(responseDto.firstName());
        verify(authorRepository, times(1)).findById(id);
        verify(libraryRepository, times(1)).findAllById(request.libraryIds());
        verify(authorRepository, times(1)).save(authorCaptor.capture());
        verify(authorMapper, times(1)).toDto(any(Author.class));

        Author captured = authorCaptor.getValue();
        assertThat(captured.getFirstName()).isEqualTo(request.firstName());
        assertThat(captured.getLastName()).isEqualTo(request.lastName());
        assertThat(captured.getEmail()).isEqualTo(request.email());
    }

    @Test
    void findAuthorByName() {
        when(authorRepository.findAuthorByFirstName(anyString())).thenReturn(Optional.of(savedAuthor));
        when(authorMapper.toDto(savedAuthor)).thenReturn(responseDto);
        var result = Optional.of(authorService.findAuthorByName(request.firstName()));
        assertThat(result.get().firstName()).isEqualTo(savedAuthor.getFirstName());
        verify(authorRepository,times(1)).findAuthorByFirstName(anyString());
        verify(authorMapper,times(1)).toDto(savedAuthor);
    }
    @Test
    void whenUserNotFound_throws_NOT_FOUND_By_Name(){
        when(authorRepository.findAuthorByFirstName(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authorService.findAuthorByName(anyString()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void deleteAuthor() {
        long authorId = 1l;
        when(authorRepository.findById(authorId)).thenReturn(Optional.of(savedAuthor));
        authorService.deleteAuthor(authorId);
        verify(authorRepository,times(1)).delete(savedAuthor);
    }
}