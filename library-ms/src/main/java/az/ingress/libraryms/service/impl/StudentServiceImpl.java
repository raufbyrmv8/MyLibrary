package az.ingress.libraryms.service.impl;

import az.ingress.libraryms.exception.NotFoundException;
import az.ingress.libraryms.mapper.StudentMapper;
import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Student;
import az.ingress.libraryms.model.enums.Exceptions;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.BookRepository;
import az.ingress.libraryms.repository.StudentRepository;
import az.ingress.libraryms.service.StudentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final StudentMapper studentMapper;
    @Override
    @Transactional
    public CreateStudentResponseDto createStudent(CreateStudentRequestDto dto) {
        Student student = studentMapper.toStudent(dto);

        Set<Book> books = new HashSet<>(bookRepository.findAllById(dto.bookIds()));
        Set<Author>authors = new HashSet<>(authorRepository.findAllById(dto.authorIds()));

        student.setAuthors(authors);
        student.setBookSet(books);

        Student savedStudent = studentRepository.save(student);
        Student loaded = studentRepository.findGraphById(savedStudent.getId())
                .orElseThrow(() -> new IllegalStateException("Student not found after save"));

        return studentMapper.toDto(loaded);
    }

    @Override
    public CreateStudentResponseDto findById(long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        return studentMapper.toDto(student);
    }

    @Override
    public List<CreateStudentResponseDto> findAll() {
        List<Student> student = studentRepository.findAll();
        return student.stream()
                .map(student1 -> studentMapper.toDto(student1))
                .toList();
    }

    @Override
    public CreateStudentResponseDto findStudentByBookId(long id) {
        Student student = studentRepository.findStudentByBookSetId(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        return studentMapper.toDto(student);
    }

    @Override
    public CreateStudentResponseDto findStudentByAuthorId(long id) {
        Student student = studentRepository.findStudentByAuthorsId(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, id));
        return studentMapper.toDto(student);
    }

    @Override
    @Transactional
    public CreateStudentResponseDto updateStudent(long id, CreateStudentRequestDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, "studentId=" + id));

        if (dto.name() != null) student.setName(dto.name());
        if (dto.age()  != null) student.setAge(dto.age());

        if (dto.bookIds() != null) {
            Set<Long> requestedBooksIds = new HashSet<>(dto.bookIds());
            List<Book> foundBooks = bookRepository.findAllById(requestedBooksIds);
            Set<Book>books = new HashSet<>(foundBooks);

            Set<Long> foundBookIds = books.stream().map(Book::getId)
                    .collect(Collectors.toSet());
            requestedBooksIds.removeAll(foundBookIds);

            if (!requestedBooksIds.isEmpty()) {
                throw new NotFoundException(Exceptions.NOT_FOUND, "bookIds=" + requestedBooksIds);
            }
            student.setBookSet(books);
        }
        if (dto.authorIds() != null) {
            Set<Long>requestedAuthorIds = new HashSet<>(dto.authorIds());
            List<Author>foundAuthors = authorRepository.findAllById(requestedAuthorIds);
            Set<Author>authors = new HashSet<>(foundAuthors);

            Set<Long> foundAuthorIds = authors.stream().map(Author::getId)
                    .collect(Collectors.toSet());
            requestedAuthorIds.removeAll(foundAuthorIds);

            if (!requestedAuthorIds.isEmpty()) {
                throw new NotFoundException(Exceptions.NOT_FOUND, "authorIds=" + requestedAuthorIds);
            }
            student.setAuthors(authors);
        }
        Student saved = studentRepository.save(student);

        Student loaded = studentRepository.findGraphById(saved.getId())
                .orElseThrow(() -> new IllegalStateException("Student not found after update"));

        return studentMapper.toDto(loaded);
    }

    @Override
    public void deleteStudent(long id) {
      Student student = studentRepository.findById(id)
              .orElseThrow(()-> new NotFoundException(Exceptions.NOT_FOUND, "student-id " + id));
      studentRepository.delete(student);
    }
}
