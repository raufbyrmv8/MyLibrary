package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.AuthorCreateResponseDto;
import az.ingress.libraryms.model.dto.CreateBookRequestDto;
import az.ingress.libraryms.model.dto.CreateBookResponseDto;
import az.ingress.libraryms.model.enums.Genre;
import az.ingress.libraryms.service.AuthorService;
import az.ingress.libraryms.service.BookService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {
    @Mock
    private BookService bookService;
    @InjectMocks
    private BookController bookController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto(
            "Ferrarisini satan rahib",
            BigDecimal.TEN,
            Genre.FANTASY,
            25l,
            Set.of(24l)
    );
    CreateBookResponseDto dto = new CreateBookResponseDto(
            2l, "Ferrarisini satan rahib", BigDecimal.TEN,Genre.FANTASY,"Robin",Set.of("Ganjlik"));
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createBook() throws Exception{
        String json = objectMapper.writeValueAsString(createBookRequestDto);
        mockMvc.perform(
                post("/api/v1/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        ).andExpect(status().isOk());

        verify(bookService, times(1)).createBook(any(CreateBookRequestDto.class));
    }

    @Test
    void findAll()throws Exception {
        when(bookService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/book/find-all")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].bookName").value("Ferrarisini satan rahib"));

        verify(bookService, times(1)).findAll();
    }

    @Test
    void findById() throws Exception {
        long id = 2l;
        when(bookService.findById(anyLong())).thenReturn(dto);
        mockMvc.perform(
                        get("/api/v1/book/{id}",id)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("Ferrarisini satan rahib"));
        verify(bookService,times(1)).findById(anyLong());
    }

    @Test
    void findBookByAuthorId() throws Exception{
        long authorId = 2l;
        when(bookService.findBookByAuthorId(authorId)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/book/get/{authorId}", authorId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("Ferrarisini satan rahib"));

        verify(bookService, times(1)).findBookByAuthorId(authorId);
    }

    @Test
    void findBooksByAuthorId() throws Exception{
        long authorId = 2l;
        when(bookService.findBooksByAuthorId(authorId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/book/find-all/{authorId}", authorId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].bookName").value("Ferrarisini satan rahib"));

        verify(bookService, times(1)).findBooksByAuthorId(authorId);
    }

    @Test
    void updateBook() throws Exception{
        long id = 5L;
        when(bookService.updateBook(eq(id), any(CreateBookRequestDto.class))).thenReturn(dto);

        mockMvc.perform(put("/api/v1/book/update/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBookRequestDto))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.bookName").value("Ferrarisini satan rahib"));

        verify(bookService, times(1)).updateBook(eq(id), any(CreateBookRequestDto.class));
    }

    @Test
    void deleteBook() throws Exception{
        long id = 9L;

        doNothing().when(bookService).deleteBook(id);

        mockMvc.perform(delete("/api/v1/book/delete/{id}", id))
                .andExpect(status().isOk());

        verify(bookService, times(1)).deleteBook(id);
    }
}