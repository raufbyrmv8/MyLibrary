package az.ingress.libraryms.controller;
import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@Slf4j
@RequestMapping("/api/v1/author")
@RequiredArgsConstructor
public class AuthorController {
    private final AuthorService authorService;

    @PostMapping
    public ResponseEntity<AuthorCreateResponseDto> createAuthor(@RequestBody AuthorCreateRequestDto authorCreateRequestDto){
        log.info("Author controller request create-author :{} ", authorCreateRequestDto);
        AuthorCreateResponseDto createResponseDto = authorService.createAuthor(authorCreateRequestDto);
        log.info("Author controller response create-author :{} ", createResponseDto);
        return ResponseEntity.ok(createResponseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthorCreateResponseDto> findAuthorById(@PathVariable long id){
        log.info("Author controller request id for find by id : {} ", id);
        AuthorCreateResponseDto authorCreateResponseDto = authorService.findById(id);
        log.info("Author controller response values : {} ", authorCreateResponseDto);
        return ResponseEntity.ok(authorCreateResponseDto);
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<AuthorCreateResponseDto>> findAll(){
        List<AuthorCreateResponseDto> findAll = authorService.findAll();
        log.info("find all values : {} ", findAll);
        return ResponseEntity.ok(findAll);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<AuthorCreateResponseDto> updateAuthor(@PathVariable long id, @RequestBody AuthorCreateRequestDto authorCreateRequestDto){
        AuthorCreateResponseDto authorCreateResponseDto = authorService.updateAuthor(id,authorCreateRequestDto);
        log.info("update author : {} ", authorCreateResponseDto);
        return ResponseEntity.ok(authorCreateResponseDto);
    }

    @GetMapping("/get/{name}")
    public ResponseEntity<AuthorCreateResponseDto> findAuthorByName(@PathVariable String name){
        log.info("Author controller request id for find by id : {} ", name);
        AuthorCreateResponseDto authorCreateResponseDto = authorService.findAuthorByName(name);
        log.info("Author controller response values : {} ", authorCreateResponseDto);
        return ResponseEntity.ok(authorCreateResponseDto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteAuthorById(@PathVariable long id){
        authorService.deleteAuthor(id);
    }

}
