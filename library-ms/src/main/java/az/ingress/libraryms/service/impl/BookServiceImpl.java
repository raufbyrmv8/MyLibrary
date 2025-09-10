package az.ingress.libraryms.service.impl;

import az.ingress.common.kafka.CreateBookForAuthorDto;
import az.ingress.common.kafka.CreateBookForStudentDto;
import az.ingress.libraryms.exception.NotFoundException;
import az.ingress.libraryms.mapper.BookMapper;
import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.entity.Author;
import az.ingress.libraryms.model.entity.Book;
import az.ingress.libraryms.model.entity.Library;
import az.ingress.libraryms.model.entity.Student;
import az.ingress.libraryms.model.enums.Exceptions;
import az.ingress.libraryms.model.enums.Genre;
import az.ingress.libraryms.producer.KafkaProducer;
import az.ingress.libraryms.repository.AuthorRepository;
import az.ingress.libraryms.repository.BookRepository;
import az.ingress.libraryms.repository.LibraryRepository;
import az.ingress.libraryms.repository.StudentRepository;
import az.ingress.libraryms.service.BookService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final StudentRepository studentRepository;
    private final LibraryRepository libraryRepository;
    private final BookMapper bookMapper;
    private final KafkaProducer kafkaProducer;
    @Value("${kafka.topic.create-book}")
    private String CREATE_BOOK_TOPIC;
    @Value("${kafka.topic.create-book-student}")
    private String CREATE_BOOK_STUDENT_TOPIC;
    @Override
    @Transactional
    public CreateBookResponseDto createBook(CreateBookRequestDto dto) {
        Author author = authorRepository.findById(dto.authorIds())
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, "authorId=" + dto.authorIds()));

        Student student = studentRepository.findStudentByAuthorsId(dto.authorIds())
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, "authorId=" + dto.authorIds()));
        Set<Library> libraries = new HashSet<>(libraryRepository.findAllById(dto.libraryIds()));
        Set<Long> missing = new HashSet<>(dto.libraryIds());
        for (Library l : libraries) {
            missing.remove(l.getId());
        }
        if (!missing.isEmpty()) {
            throw new NotFoundException(Exceptions.NOT_FOUND, "libraryIds=" + missing);
        }

        BigDecimal price = dto.price().setScale(2, RoundingMode.HALF_UP);
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("price must be >= 0");
        }

        Genre genre = dto.genre();

        Book book = Book.builder()
                .name(dto.bookName())
                .author(author)
                .libraries(libraries)
                .genre(genre)
                .price(price)
                .build();

        Book saved = bookRepository.save(book);
        kafkaProducer.sendNewCreateBookToAuthor(CREATE_BOOK_TOPIC, new CreateBookForAuthorDto(author.getEmail(),saved.getName(), author.getFirstName(), author.getLastName(), dto.authorIds()));
        kafkaProducer.sendNewCreateBookToStudent(CREATE_BOOK_STUDENT_TOPIC, new CreateBookForStudentDto(student.getEmail(), student.getName(), author.getFirstName(), author.getLastName(), dto.authorIds()));
        return bookMapper.toDto(saved);
    }

    @Override
    public List<CreateBookResponseDto> findAll() {
        List<Book> bookList = bookRepository.findAll();
        return bookList.stream()
                .map(bookMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public CreateBookResponseDto findById(long id) {
        Book response = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, id));
        return bookMapper.toDto(response);
    }

    @Override
    public CreateBookResponseDto findBookByAuthorId(long id) {
        Book book = bookRepository.findTopByAuthorIdOrderByIdDesc(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        return bookMapper.toDto(book);
    }

    @Override
    public List<CreateBookResponseDto> findBooksByAuthorId(long id) {
        List<Book> bookList = bookRepository.findAllByAuthorIdOrderByIdDesc(id);
        if (bookList.isEmpty()){
            throw new NotFoundException(Exceptions.NOT_FOUND,id);
        }
        return bookList.stream()
                .map(bookMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CreateBookResponseDto updateBook(long id, CreateBookRequestDto dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));

        Author author = authorRepository.findById(dto.authorIds())
                        .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND, dto.authorIds()));

        Set<Library> libraries = new HashSet<>(libraryRepository.findAllById(dto.libraryIds()));

        Set<Long>missing = new HashSet<>(dto.libraryIds());

        for (Library l : libraries) {
            missing.remove(l.getId());
        }
        if (!missing.isEmpty()) {
            throw new NotFoundException(Exceptions.NOT_FOUND, "libraryIds=" + missing);
        }
        book.setName(dto.bookName());
        book.setPrice(dto.price().setScale(2, RoundingMode.HALF_UP));
        book.setGenre(dto.genre());
        book.setAuthor(author);
        book.setLibraries(libraries);

        Book updated = bookRepository.save(book);
        return bookMapper.toDto(updated);
    }

    @Override
    public void deleteBook(long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(Exceptions.NOT_FOUND,id));
        bookRepository.delete(book);
    }
}
