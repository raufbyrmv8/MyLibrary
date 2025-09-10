package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.LibraryRequestDto;
import az.ingress.libraryms.model.dto.LibraryResponseDto;
import az.ingress.libraryms.service.LibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library")
@RequiredArgsConstructor
@Slf4j
public class LibraryController {
    private final LibraryService libraryService;

    @PostMapping
    public ResponseEntity<LibraryResponseDto> createLibrary(@RequestBody LibraryRequestDto libraryRequestDto) {
        log.info("Library request values : {} ", libraryRequestDto);
        LibraryResponseDto response = libraryService.createLibrary(libraryRequestDto);
        log.info("Library response values : {} ", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<LibraryResponseDto> findById(@PathVariable long id){
        log.info("Library request id : {} ", id);
        LibraryResponseDto response = libraryService.findById(id);
        log.info("Library response values : {} ", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<LibraryResponseDto>> findAll() {
        List<LibraryResponseDto> findAll = libraryService.findAll();
        log.info("Response values find-all : {} ", findAll);
        return ResponseEntity.ok(findAll);
    }
    @GetMapping("/find/name/{authorName}")
    public ResponseEntity<List<LibraryResponseDto>> findLibraryByAuthorName(@PathVariable String authorName) {
        List<LibraryResponseDto> libraryResponseDto = libraryService.findLibraryByAuthorName(authorName);
        log.info("Response values find-author name : {} ", libraryResponseDto);
        return ResponseEntity.ok(libraryResponseDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibraryResponseDto> updateLibrary(@PathVariable long id, @RequestBody LibraryRequestDto libraryRequestDto){
        log.info("Library request values: {}, id: {} ", id,libraryRequestDto);
        LibraryResponseDto response = libraryService.updateLibrary(id,libraryRequestDto);
        log.info("Library response values :{} ", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{name}")
    public ResponseEntity<LibraryResponseDto> findLibraryByName(@PathVariable String name){
        log.info("Library request values :{} ",name);
        LibraryResponseDto response = libraryService.findLibraryByName(name);
        log.info("Library response values :{} ", response);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public void deleteLibraryById(@PathVariable long id){
        log.info("Request library delete id :{} ", id);
        libraryService.deleteLibrary(id);
    }
}
