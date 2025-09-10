package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.service.AuthorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.Set;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthorControllerTest {
    @Mock
    private AuthorService authorService;
    @InjectMocks
    private AuthorController authorController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    AuthorCreateRequestDto authorCreateRequestDto = new AuthorCreateRequestDto(
            "Robin",
            "Sharma",
            "robin@gmail.com",
            "25",
            "Azerbaijan",
            Set.of(2l)
    );
    AuthorCreateResponseDto dto = new AuthorCreateResponseDto(
            2l, "Robin", "Sharma", Set.of("10","20")
    );
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authorController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createAuthor() throws Exception {
        String json = objectMapper.writeValueAsString(authorCreateRequestDto);
        mockMvc.perform(
                post("/api/v1/author")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        ).andExpect(status().isOk());

        verify(authorService, times(1)).createAuthor(any(AuthorCreateRequestDto.class));
    }

    @Test
    void findAuthorById() throws Exception{
        long id = 2l;
        when(authorService.findById(anyLong())).thenReturn(dto);
        mockMvc.perform(
                get("/api/v1/author/{id}",id)
                        .accept(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk())
                        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                        .andExpect(jsonPath("$.firstName").value("Robin"))
                        .andExpect(jsonPath("$.lastName").value("Sharma"))
                        .andExpect(jsonPath("$.libraries").isArray());
        verify(authorService,times(1)).findById(anyLong());
    }

    @Test
    void findAll() throws Exception {
        when(authorService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/author/find-all")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].firstName").value("Robin"));

        verify(authorService, times(1)).findAll();
    }

    @Test
    void updateAuthor()throws Exception {
        long id = 5L;
        when(authorService.updateAuthor(eq(id), any(AuthorCreateRequestDto.class))).thenReturn(dto);

        mockMvc.perform(put("/api/v1/author/update/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authorCreateRequestDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.firstName").value("Robin"))
                .andExpect(jsonPath("$.lastName").value("Sharma"))
                .andExpect(jsonPath("$.libraries").isArray());

        verify(authorService, times(1)).updateAuthor(eq(id), any(AuthorCreateRequestDto.class));
    }

    @Test
    void findAuthorByName() throws Exception{
        String name = "Robin";
        when(authorService.findAuthorByName(name)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/author/get/{name}", name)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.firstName").value("Robin"))
                .andExpect(jsonPath("$.lastName").value("Sharma"));

        verify(authorService, times(1)).findAuthorByName(name);
    }

    @Test
    void deleteAuthorById() throws Exception{
        long id = 9L;

        doNothing().when(authorService).deleteAuthor(id);

        mockMvc.perform(delete("/api/v1/author/delete/{id}", id))
                .andExpect(status().isOk());

        verify(authorService, times(1)).deleteAuthor(id);
    }
}