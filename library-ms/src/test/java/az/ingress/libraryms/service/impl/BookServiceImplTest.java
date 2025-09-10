package az.ingress.libraryms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;
import az.ingress.libraryms.mapper.BookMapper;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Library;
import az.ingress.libraryms.model.entity.Student;
import az.ingress.libraryms.model.enums.Genre;
import az.ingress.libraryms.producer.KafkaProducer;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.BookRepository;
import az.ingress.libraryms.repository.LibraryRepository;
import az.ingress.libraryms.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {
    @Mock
    private BookRepository bookRepository;
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private LibraryRepository libraryRepository;
    @Mock private BookMapper bookMapper;
    @Mock private KafkaProducer kafkaProducer;
    @InjectMocks
    private BookServiceImpl bookService;
    @Captor
    private ArgumentCaptor<Book> bookCaptor;
    private Author author;
    private Student student;
    private Library lib1;
    private Library lib2;
    private Book book;
    private CreateBookRequestDto req;
    private CreateBookResponseDto expectedResp;

    private static final String TOPIC_AUTHOR = "book-created-author";
    private static final String TOPIC_STUDENT = "book-created-student";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(bookService, "CREATE_BOOK_TOPIC", TOPIC_AUTHOR);
        ReflectionTestUtils.setField(bookService, "CREATE_BOOK_STUDENT_TOPIC", TOPIC_STUDENT);

        lib1 = new Library();
        lib1.setName("Central");
        lib1.setId(11L);

        lib2 = new Library();
        lib2.setName("Downtown");
        lib2.setId(22l);

        author = Author.builder()
                .id(101L)
                .firstName("Isaac")
                .lastName("Asimov")
                .email("isaac@books.com")
                .library(new HashSet<>(Set.of(lib1, lib2)))
                .build();

        student = Student.builder()
                .id(501L)
                .name("Rauf")
                .email("rauf@student.com")
                .build();

        req = new CreateBookRequestDto(
                "Foundation",
                new BigDecimal("19.999"),
                Genre.DRAMA,
                author.getId(),
                Set.of(lib1.getId(), lib2.getId())
        );

        expectedResp = new CreateBookResponseDto(
                777L,
                "Foundation",
                new BigDecimal("20.00"),
                Genre.DRAMA,
                "Isaac Asimov",
                Set.of("Central", "Downtown")
        );
        book = Book
                .builder()
                .id(2l)
                .name("Ferrarisini satan rahib")
                .author(author)
                .genre(Genre.DRAMA)
                .libraries(new HashSet<>(Set.of(lib1, lib2)))
                .price(new BigDecimal("15.00"))
                .build();
    }

    @Test
    void createBook_happyPath() {
        when(authorRepository.findById(author.getId())).thenReturn(Optional.of(author));
        when(studentRepository.findStudentByAuthorsId(author.getId())).thenReturn(Optional.of(student));
        when(libraryRepository.findAllById(req.libraryIds())).thenReturn(List.of(lib1, lib2));

        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            return Book.builder()
                    .id(777L)
                    .name(b.getName())
                    .author(b.getAuthor())
                    .libraries(b.getLibraries())
                    .genre(b.getGenre())
                    .price(b.getPrice())
                    .build();
        });


        when(bookMapper.toDto(argThat(b -> b.getId() != null && b.getId() == 777L)))
                .thenReturn(expectedResp);
        // (alternativ) when(bookMapper.toDto(any(Book.class))).thenReturn(expectedResp);

        // Call
        CreateBookResponseDto actual = bookService.createBook(req);

        // Assertions
        assertEquals(new BigDecimal("20.00"), actual.price());
        assertEquals("Isaac Asimov", actual.authorName());
        assertEquals(Set.of("Central", "Downtown"), actual.libraryNames());

        verify(authorRepository).findById(author.getId());
        verify(studentRepository).findStudentByAuthorsId(author.getId());
        verify(libraryRepository).findAllById(req.libraryIds());

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(bookCaptor.capture());
        Book savedArg = bookCaptor.getValue();
        assertEquals("Foundation", savedArg.getName());
        assertEquals(new BigDecimal("20.00"), savedArg.getPrice());
        assertEquals(2, savedArg.getLibraries().size());

        verify(bookMapper).toDto(argThat(b -> b.getId() == 777L));

        ArgumentCaptor<CreateBookForAuthorDto> authCap = ArgumentCaptor.forClass(CreateBookForAuthorDto.class);
        verify(kafkaProducer).sendNewCreateBookToAuthor(eq(TOPIC_AUTHOR), authCap.capture());
        assertEquals("isaac@books.com", authCap.getValue().email());

        ArgumentCaptor<CreateBookForStudentDto> studCap = ArgumentCaptor.forClass(CreateBookForStudentDto.class);
        verify(kafkaProducer).sendNewCreateBookToStudent(eq(TOPIC_STUDENT), studCap.capture());
        assertEquals("rauf@student.com", studCap.getValue().email());

        verifyNoMoreInteractions(bookRepository, authorRepository, studentRepository, libraryRepository, bookMapper, kafkaProducer);
    }

    @Test
    void findAll() {
        when(bookRepository.findAll()).thenReturn(List.of(book));
        when(bookMapper.toDto(any(Book.class))).thenReturn(expectedResp);
        List<CreateBookResponseDto> responseDtoList = bookService.findAll();
        assertThat(responseDtoList.getFirst().authorName()).isEqualTo(book.getAuthor().getFirstName() + " " + book.getAuthor().getLastName());
        verify(bookRepository,times(1)).findAll();
        verify(bookMapper,times(1)).toDto(any(Book.class));
    }

    @Test
    void findById() {
        when(bookRepository.findById(anyLong())).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(expectedResp);
        var result = Optional.ofNullable(bookService.findById(1l));
        assertThat(result.get().bookName()).isEqualTo(expectedResp.bookName());
        verify(bookRepository,times(1)).findById(anyLong());
        verify(bookMapper).toDto(book);
    }

    @Test
    void whenBookNotFound_throws_NOT_FOUND(){
        when(bookRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void findBookByAuthorId() {
        when(bookRepository.findTopByAuthorIdOrderByIdDesc(anyLong())).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(expectedResp);
        var result = Optional.of(bookService.findBookByAuthorId(req.authorIds()));
        assertThat(result.get().bookName()).isEqualTo(expectedResp.bookName());
        verify(bookRepository,times(1)).findTopByAuthorIdOrderByIdDesc(anyLong());
        verify(bookMapper,times(1)).toDto(book);
    }
    @Test
    void whenBookNotFound_throws_NOT_FOUND_By_Author_Id(){
        when(bookRepository.findTopByAuthorIdOrderByIdDesc(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findBookByAuthorId(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void findBooksByAuthorId() {
        when(bookRepository.findAllByAuthorIdOrderByIdDesc(anyLong())).thenReturn(List.of(book));
        when(bookMapper.toDto(book)).thenReturn(expectedResp);
        var result = Optional.of(bookService.findBooksByAuthorId(req.authorIds()));
        assertThat(result.get().getFirst().bookName()).isEqualTo(expectedResp.bookName());
        verify(bookRepository,times(1)).findAllByAuthorIdOrderByIdDesc(anyLong());
        verify(bookMapper,times(1)).toDto(book);
    }
    @Test
    void whenBookNotFound_throws_NOT_FOUND_By_Author_Id_Books(){
        when(bookRepository.findAllByAuthorIdOrderByIdDesc(anyLong())).thenReturn(List.of());

        assertThatThrownBy(() -> bookService.findBooksByAuthorId(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void updateBook() {
        long id = 99L;

        when(bookRepository.findById(anyLong())).thenReturn(Optional.of(book));
        when(libraryRepository.findAllById(req.libraryIds()))
                .thenReturn(Set.of(lib1, lib2).stream().toList());
        when(authorRepository.findById(req.authorIds())).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(bookMapper.toDto(any(Book.class))).thenReturn(expectedResp);

        var result = bookService.updateBook(id, req);

        assertThat(result.bookName()).isEqualTo(expectedResp.bookName());

        verify(bookRepository, times(1)).findById(id);
        verify(authorRepository, times(1)).findById(req.authorIds());
        verify(libraryRepository, times(1)).findAllById(req.libraryIds());
        verify(bookRepository).save(bookCaptor.capture());
        verify(bookMapper, times(1)).toDto(any(Book.class));

        Book captured = bookCaptor.getValue();
        assertThat(captured.getName()).isEqualTo(req.bookName());
    }

    @Test
    void deleteBook() {
        long bookId = 1l;
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        bookService.deleteBook(bookId);
        verify(bookRepository,times(1)).delete(book);
    }
}