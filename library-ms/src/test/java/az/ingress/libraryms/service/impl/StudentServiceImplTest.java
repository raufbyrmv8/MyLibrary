package az.ingress.libraryms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.libraryms.mapper.StudentMapper;
import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Student;
import az.ingress.libraryms.model.enums.Genre;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.BookRepository;
import az.ingress.libraryms.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private StudentMapper studentMapper;
    @InjectMocks
    private StudentServiceImpl studentService;
    @Captor
    private ArgumentCaptor<Student> studentCaptor;
    private Book book;
    private Author author;
    private Student student;
    private CreateStudentRequestDto req;
    private CreateStudentResponseDto expectedResp;
    @BeforeEach
    void setUp(){
        author = Author.builder()
                .id(101L)
                .firstName("Isaac")
                .lastName("Asimov")
                .email("isaac@books.com")
                .build();
        student = Student.builder()
                .id(501L)
                .name("Rauf")
                .email("rauf@student.com")
                .build();
        req = new CreateStudentRequestDto(
                "Rauf",
                "rauf@gmail.com",
                "25",
                Set.of(25l),
                Set.of(26l)
        );
        expectedResp = new CreateStudentResponseDto(
                777L,
                "Rauf",
                "rauf@gmail.com",
                Set.of("Ferrarisini satan rahib"),
                Set.of("Isaac Asimov")
        );
        book = Book
                .builder()
                .id(2l)
                .name("Ferrarisini satan rahib")
                .author(author)
                .genre(Genre.DRAMA)
                .price(new BigDecimal("15.00"))
                .build();
    }
    @Test
    void createStudent() {
        when(studentMapper.toStudent(req)).thenReturn(student);
        when(bookRepository.findAllById(req.bookIds())).thenReturn(List.of(book));
        when(authorRepository.findAllById(req.authorIds())).thenReturn(List.of(author));
        when(studentRepository.save(any(Student.class))).thenReturn(student);
        when(studentRepository.findGraphById(anyLong())).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(expectedResp);
        CreateStudentResponseDto result = studentService.createStudent(req);

        assertEquals(Set.of("Ferrarisini satan rahib"), result.bookName());

        verify(studentMapper,times(1)).toStudent(req);
        verify(bookRepository,times(1)).findAllById(req.bookIds());
        verify(authorRepository,times(1)).findAllById(req.authorIds());
        verify(studentRepository,times(1)).findGraphById(anyLong());
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());
        Student savedArg = studentCaptor.getValue();
        assertEquals("Rauf", savedArg.getName());
        verify(studentMapper).toDto(argThat(b -> b.getId() == 501L));
        verifyNoMoreInteractions(bookRepository, authorRepository, studentRepository, studentMapper);
    }

    @Test
    void findById() {
        when(studentRepository.findById(anyLong())).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(expectedResp);
        var result = Optional.ofNullable(studentService.findById(1l));
        assertThat(result.get().bookName()).isEqualTo(expectedResp.bookName());
        verify(studentRepository,times(1)).findById(anyLong());
        verify(studentMapper).toDto(student);
    }
    @Test
    void whenStudentNotFound_throws_NOT_FOUND(){
        when(studentRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void findAll() {
        when(studentRepository.findAll()).thenReturn(List.of(student));
        when(studentMapper.toDto(any(Student.class))).thenReturn(expectedResp);
        List<CreateStudentResponseDto> responseDtoList = studentService.findAll();
        assertThat(responseDtoList.getFirst().name()).isEqualTo(student.getName());
        verify(studentRepository,times(1)).findAll();
        verify(studentMapper,times(1)).toDto(any(Student.class));
    }

    @Test
    void findStudentByBookId() {
        when(studentRepository.findStudentByBookSetId(anyLong())).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(expectedResp);
        var result = Optional.of(studentService.findStudentByBookId(anyLong()));
        assertThat(result.get().name()).isEqualTo(expectedResp.name());
        verify(studentRepository,times(1)).findStudentByBookSetId(anyLong());
        verify(studentMapper,times(1)).toDto(student);
    }
    @Test
    void whenStudentNotFound_throws_NOT_FOUND_By_Book_Id(){
        when(studentRepository.findStudentByBookSetId(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findStudentByBookId(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void findStudentByAuthorId() {
        when(studentRepository.findStudentByAuthorsId(anyLong())).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(expectedResp);
        var result = Optional.of(studentService.findStudentByAuthorId(anyLong()));
        assertThat(result.get().name()).isEqualTo(expectedResp.name());
        verify(studentRepository,times(1)).findStudentByAuthorsId(anyLong());
        verify(studentMapper,times(1)).toDto(student);
    }
    @Test
    void whenStudentNotFound_throws_NOT_FOUND_By_Author_Id(){
        when(studentRepository.findStudentByAuthorsId(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findStudentByAuthorId(anyLong()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }

    @Test
    void updateStudent() {
        long id = 99L;
        book.setId(25L);
        author.setId(26L);
        when(studentRepository.findById(id)).thenReturn(Optional.of(student));
        when(bookRepository.findAllById(any())).thenReturn(List.of(book));
        when(authorRepository.findAllById(any())).thenReturn(List.of(author));
        when(studentRepository.save(any(Student.class))).thenReturn(student);
        when(studentRepository.findGraphById(anyLong())).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(expectedResp);
        var result = studentService.updateStudent(id,req);

        assertThat(result.name()).isEqualTo(expectedResp.name());

        verify(studentRepository, times(1)).findById(id);
        verify(bookRepository).findAllById(any());
        verify(authorRepository).findAllById(any());
        verify(studentRepository).save(studentCaptor.capture());
        verify(studentMapper, times(1)).toDto(any(Student.class));

        Student captured = studentCaptor.getValue();
        assertThat(captured.getName()).isEqualTo(req.name());
    }
    @Test
    void deleteStudent() {
        long studentId = 1l;
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        studentService.deleteStudent(studentId);
        verify(studentRepository,times(1)).delete(student);
    }
}