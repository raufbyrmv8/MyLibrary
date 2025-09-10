package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;
import az.ingress.libraryms.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService service;

    @PostMapping
    public ResponseEntity<CreateStudentResponseDto> createStudent(@RequestBody CreateStudentRequestDto dto){
        CreateStudentResponseDto responseDto = service.createStudent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreateStudentResponseDto> findById(@PathVariable long id){
        CreateStudentResponseDto responseDto = service.findById(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/find-all")
    public ResponseEntity<List<CreateStudentResponseDto>> findAll(){
        List<CreateStudentResponseDto> responseDto = service.findAll();
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/book/{id}")
    public ResponseEntity<CreateStudentResponseDto> findStudentByBookId(@PathVariable long id){
        CreateStudentResponseDto responseDto = service.findStudentByBookId(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/author/{id}")
    public ResponseEntity<CreateStudentResponseDto> findStudentByAuthorId(@PathVariable long id){
        CreateStudentResponseDto responseDto = service.findStudentByAuthorId(id);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CreateStudentResponseDto> updateStudent(@PathVariable long id, @RequestBody CreateStudentRequestDto dto){
        CreateStudentResponseDto responseDto = service.updateStudent(id,dto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteStudent(@PathVariable long id){
        service.deleteStudent(id);
    }
}
