package az.ingress.libraryms.service;

import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;

import java.util.List;

public interface StudentService {
    CreateStudentResponseDto createStudent(CreateStudentRequestDto dto);
    CreateStudentResponseDto findById(long id);
    List<CreateStudentResponseDto>findAll();
    CreateStudentResponseDto findStudentByBookId(long id);
    CreateStudentResponseDto findStudentByAuthorId(long id);
    CreateStudentResponseDto updateStudent(long id, CreateStudentRequestDto dto);
    void deleteStudent(long id);

}
