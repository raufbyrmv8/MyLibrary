package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/book")
public class BookController {
    private final BookService bookService;


    @PostMapping
    public ResponseEntity<CreateBookResponseDto> createBook(@RequestBody CreateBookRequestDto dto){
        log.info("Request create book : {}", dto);
        CreateBookResponseDto createBookResponseDto = bookService.createBook(dto);
        log.info("Response create book :{} ", createBookResponseDto);
        return ResponseEntity.ok(createBookResponseDto);
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<CreateBookResponseDto>> findAll(){
        List<CreateBookResponseDto> bookResponseDtoList = bookService.findAll();
        log.info("Response list books :{} ", bookResponseDtoList);
        return ResponseEntity.ok(bookResponseDtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreateBookResponseDto> findById(@PathVariable long id){
        log.info("Request id to database : {}", id);
        CreateBookResponseDto bookResponseDto = bookService.findById(id);
        log.info("Response books with id :{} ", bookResponseDto);
        return ResponseEntity.ok(bookResponseDto);
    }

    @GetMapping("/get/{authorId}")
    public ResponseEntity<CreateBookResponseDto> findBookByAuthorId(@PathVariable long authorId){
        log.info("Request id to database : {}", authorId);
        CreateBookResponseDto bookResponseDto = bookService.findBookByAuthorId(authorId);
        log.info("Response books with id :{} ", bookResponseDto);
        return ResponseEntity.ok(bookResponseDto);
    }

    @GetMapping("/find-all/{authorId}")
    public ResponseEntity<List<CreateBookResponseDto>> findBooksByAuthorId(@PathVariable long authorId){
        log.info("Request id to database : {}", authorId);
        List<CreateBookResponseDto> bookResponseDto = bookService.findBooksByAuthorId(authorId);
        log.info("Response books with id :{} ", bookResponseDto);
        return ResponseEntity.ok(bookResponseDto);
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<CreateBookResponseDto> updateBook(@PathVariable long id, @RequestBody CreateBookRequestDto dto){
        log.info("Request update book :{} ,:{}", id, dto);
        CreateBookResponseDto createBookResponseDto = bookService.updateBook(id,dto);
        log.info("Response updated book :{} ", createBookResponseDto);
        return ResponseEntity.ok(createBookResponseDto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteBook(@PathVariable long id){
        bookService.deleteBook(id);
    }
}
