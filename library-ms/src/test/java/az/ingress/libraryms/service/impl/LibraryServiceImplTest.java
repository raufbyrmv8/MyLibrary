package az.ingress.libraryms.service.impl;

import az.ingress.libraryms.exception.NotFoundException;
import az.ingress.libraryms.mapper.AuthorMapper;
import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.dto.LibraryRequestDto;
import az.ingress.libraryms.model.dto.LibraryResponseDto;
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
import org.modelmapper.ModelMapper;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceImplTest {
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private LibraryRepository libraryRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private LibraryServiceImpl libraryService;
    @Captor
    private ArgumentCaptor<Library> libraryCaptor;
    private LibraryRequestDto requestDto;
    private Library libraryToSave;
    private Library librarySaved;
    private Author author;
    private LibraryResponseDto responseDto;
    @BeforeEach
    void setUp() {
        requestDto = LibraryRequestDto.builder()
                .name("Ganjlik mall")
                .build();

        libraryToSave = new Library("Ganjlik mall");

        librarySaved = new Library("Ganjlik mall");
        responseDto = LibraryResponseDto.builder()
                .id(10L)
                .name("Central Library")
                .build();
        author = Author.builder()
                .id(10L)
                .firstName("Rauf")
                .lastName("Bayramov")
                .library(new HashSet<>(Collections.singletonList(libraryToSave)))
                .build();

    }

    @Test
    void createLibrary() {
        when(modelMapper.map(requestDto,Library.class)).thenReturn(libraryToSave);
        when(libraryRepository.save(any(Library.class))).thenReturn(librarySaved);

        LibraryResponseDto result = libraryService.createLibrary(requestDto);
        assertNotNull(result);
        assertEquals("Ganjlik mall", result.getName());
        verify(modelMapper).map(requestDto, Library.class);
        verify(libraryRepository).save(libraryCaptor.capture());
        Library captured = libraryCaptor.getValue();
        assertEquals("Ganjlik mall", captured.getName());
        verifyNoMoreInteractions(modelMapper, libraryRepository, authorRepository);

    }

    @Test
    void findById() {
        long id = 10L;
        when(libraryRepository.findById(id)).thenReturn(Optional.of(libraryToSave));
        when(modelMapper.map(libraryToSave, LibraryResponseDto.class)).thenReturn(responseDto);

        // act
        LibraryResponseDto result = libraryService.findById(id);

        // assert
        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Central Library", result.getName());

        // verify interactions
        verify(libraryRepository).findById(id);
        verify(modelMapper).map(libraryToSave, LibraryResponseDto.class);
        verifyNoMoreInteractions(libraryRepository, modelMapper, authorRepository);
    }
    @Test
    void findById_whenNotExists_throwsNotFound() {
        long id = 999L;
        when(libraryRepository.findById(id)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> libraryService.findById(id)
        );

    }

    @Test
    void findLibraryByAuthorName() {
        String firstName = "Rauf";

        when(authorRepository.findAuthorByFirstName(firstName))
                .thenReturn(Optional.of(author));

        when(libraryRepository.findByName("Ganjlik mall"))
                .thenReturn(Optional.of(librarySaved));

        LibraryResponseDto mapped = LibraryResponseDto.builder()
                .id(5L)
                .name("Ganjlik mall")
                .build();
        when(modelMapper.map(librarySaved, LibraryResponseDto.class))
                .thenReturn(mapped);

        List<LibraryResponseDto> result = libraryService.findLibraryByAuthorName(firstName);

        assertNotNull(result);
        assertEquals(1, result.size());

        LibraryResponseDto dto = result.get(0);
        assertEquals(5L, dto.getId());
        assertEquals("Ganjlik mall", dto.getName());

        assertNotNull(dto.getAuthorCreateResponses());
        assertEquals(1, dto.getAuthorCreateResponses().size());

        AuthorCreateResponseDto inner = dto.getAuthorCreateResponses().iterator().next();
        assertEquals(10L, inner.createAuthorId());
        assertEquals("Rauf", inner.firstName());
        assertEquals("Bayramov", inner.lastName());
        assertEquals(Set.of("Ganjlik mall"), inner.libraries());

        verify(authorRepository).findAuthorByFirstName(firstName);
        verify(libraryRepository).findByName("Ganjlik mall");
        verify(modelMapper).map(librarySaved, LibraryResponseDto.class);
        verifyNoMoreInteractions(authorRepository, libraryRepository, modelMapper);
    }

    @Test
    void findAll() {
        Library anotherLibrary = new Library("Central Library");

        when(libraryRepository.findAll()).thenReturn(List.of(libraryToSave, anotherLibrary));

        LibraryResponseDto dto1 = LibraryResponseDto.builder()
                .id(1L)
                .name("Ganjlik mall")
                .build();

        LibraryResponseDto dto2 = LibraryResponseDto.builder()
                .id(2L)
                .name("Central Library")
                .build();

        when(modelMapper.map(libraryToSave, LibraryResponseDto.class)).thenReturn(dto1);
        when(modelMapper.map(anotherLibrary, LibraryResponseDto.class)).thenReturn(dto2);

        List<LibraryResponseDto> result = libraryService.findAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Ganjlik mall", result.get(0).getName());
        assertEquals("Central Library", result.get(1).getName());

        verify(libraryRepository).findAll();
        verify(modelMapper).map(libraryToSave, LibraryResponseDto.class);
        verify(modelMapper).map(anotherLibrary, LibraryResponseDto.class);
        verifyNoMoreInteractions(libraryRepository, modelMapper);

    }

    @Test
    void findLibraryByName() {
        String name = "Ganjlik mall";

        when(libraryRepository.findByName(name)).thenReturn(Optional.of(librarySaved));
        when(modelMapper.map(librarySaved, LibraryResponseDto.class)).thenReturn(responseDto);

        LibraryResponseDto result = libraryService.findLibraryByName(name);

        assertNotNull(result);
        assertEquals(responseDto.getId(), result.getId());
        assertEquals(responseDto.getName(), result.getName());

        verify(libraryRepository).findByName(name);
        verify(modelMapper).map(librarySaved, LibraryResponseDto.class);
        verifyNoMoreInteractions(libraryRepository, modelMapper);
    }
    @Test
    void findLibraryByName_notFound_throwsException() {
        String name = "Unknown Library";
        when(libraryRepository.findByName(name)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> libraryService.findLibraryByName(name));


        // interactions
        verify(libraryRepository).findByName(name);
        verifyNoMoreInteractions(libraryRepository);
        verifyNoInteractions(modelMapper);
    }

    @Test
    void updateLibrary() {
        long id = 5L;

        when(libraryRepository.findById(id)).thenReturn(Optional.of(librarySaved));

        LibraryRequestDto updateDto = LibraryRequestDto.builder()
                .name("Central Library")
                .build();

        Library updatedEntity = new Library("Central Library");
        when(libraryRepository.save(any(Library.class))).thenReturn(updatedEntity);
        LibraryResponseDto mapped = LibraryResponseDto.builder()
                .id(10L)
                .name("Central Library")
                .build();
        when(modelMapper.map(updatedEntity, LibraryResponseDto.class)).thenReturn(mapped);

        LibraryResponseDto result = libraryService.updateLibrary(id, updateDto);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Central Library", result.getName());

        verify(libraryRepository).findById(id);
        verify(libraryRepository).save(libraryCaptor.capture());
        Library savedArg = libraryCaptor.getValue();
        assertEquals("Central Library", savedArg.getName());

        verify(modelMapper).map(updatedEntity, LibraryResponseDto.class);
        verifyNoMoreInteractions(libraryRepository, modelMapper);
    }

    @Test
    void updateLibrary_notFound_throws() {
        // arrange
        long id = 99L;
        when(libraryRepository.findById(id)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> libraryService.updateLibrary(id, requestDto));


        verify(libraryRepository).findById(id);
        verifyNoMoreInteractions(libraryRepository);
        verifyNoInteractions(modelMapper);
    }
    @Test
    void deleteLibrary() {
        // arrange
        long id = 5L;
        when(libraryRepository.findById(id)).thenReturn(Optional.of(librarySaved));

        libraryService.deleteLibrary(id);

        verify(libraryRepository).findById(id);
        verify(libraryRepository).delete(librarySaved);
        verifyNoMoreInteractions(libraryRepository);
        verifyNoInteractions(modelMapper);
    }
    @Test
    void deleteLibrary_notFound_throws() {
        // arrange
        long id = 99L;
        when(libraryRepository.findById(id)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> libraryService.deleteLibrary(id));

        verify(libraryRepository).findById(id);
        verifyNoMoreInteractions(libraryRepository);
        verifyNoInteractions(modelMapper);
    }
}