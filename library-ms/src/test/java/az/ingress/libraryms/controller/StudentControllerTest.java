package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.dto.CreateStudentRequestDto;
import az.ingress.libraryms.model.dto.CreateStudentResponseDto;
import az.ingress.libraryms.model.enums.Genre;
import az.ingress.libraryms.service.BookService;
import az.ingress.libraryms.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {
    @Mock
    private StudentService studentService;
    @InjectMocks
    private StudentController studentController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    CreateStudentRequestDto createStudentRequestDto = new CreateStudentRequestDto(
            "Rauf",
            "rauf@gmail.com",
            "25",
            Set.of(25l),
            Set.of(26l)

    );
    CreateStudentResponseDto dto = new CreateStudentResponseDto(
            2l,
            "Rauf",
            "rauf@gmail.com",
            Set.of("BookName"),
            Set.of("Robin")
    );
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createStudent() throws Exception{
        String json = objectMapper.writeValueAsString(createStudentRequestDto);
        mockMvc.perform(
                post("/api/v1/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        ).andExpect(status().isOk());

        verify(studentService, times(1)).createStudent(any(CreateStudentRequestDto.class));
    }

    @Test
    void findById() throws Exception{
        long id = 2l;
        when(studentService.findById(anyLong())).thenReturn(dto);
        mockMvc.perform(
                        get("/api/v1/student/{id}",id)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("BookName"));
        verify(studentService,times(1)).findById(anyLong());
    }

    @Test
    void findAll()throws Exception {
        when(studentService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/student/find-all")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].bookName").value("BookName"));

        verify(studentService, times(1)).findAll();
    }

    @Test
    void findStudentByBookId() throws Exception{
        long id = 2l;
        when(studentService.findStudentByBookId(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/student/book/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("BookName"));

        verify(studentService, times(1)).findStudentByBookId(id);
    }

    @Test
    void findStudentByAuthorId() throws Exception {
        long id = 2l;
        when(studentService.findStudentByAuthorId(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/student/author/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("BookName"));

        verify(studentService, times(1)).findStudentByAuthorId(id);
    }

    @Test
    void updateStudent()throws Exception {
        long id = 5L;
        when(studentService.updateStudent(eq(id), any(CreateStudentRequestDto.class))).thenReturn(dto);

        mockMvc.perform(put("/api/v1/student/update/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createStudentRequestDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("BookName"));

        verify(studentService, times(1)).updateStudent(eq(id), any(CreateStudentRequestDto.class));
    }

    @Test
    void deleteStudent() throws Exception {
        long id = 9L;

        doNothing().when(studentService).deleteStudent(id);

        mockMvc.perform(delete("/api/v1/student/delete/{id}", id))
                .andExpect(status().isOk());

        verify(studentService, times(1)).deleteStudent(id);
    }
}