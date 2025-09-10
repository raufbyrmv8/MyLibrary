package az.ingress.libraryms.controller;

import az.ingress.libraryms.model.dto.AuthorCreateRequestDto;
import az.ingress.libraryms.model.dto.LibraryRequestDto;
import az.ingress.libraryms.model.dto.LibraryResponseDto;
import az.ingress.libraryms.service.LibraryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryControllerTest {
    @Mock
    private LibraryService libraryService;
    @InjectMocks
    private LibraryController libraryController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LibraryRequestDto createReq;
    private LibraryResponseDto createResp;
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(libraryController).build();
        objectMapper = new ObjectMapper();

        createReq = LibraryRequestDto.builder()
                .name("Ganjlik mall")
                .build();

        createResp = LibraryResponseDto.builder()
                .id(10L)
                .name("Ganjlik mall")
                .authorCreateResponses(null)
                .build();
    }

    @Test
    void createLibrary() throws Exception {
        String json = objectMapper.writeValueAsString(createReq);
        mockMvc.perform(
                post("/api/v1/library")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        ).andExpect(status().isOk());

        verify(libraryService, times(1)).createLibrary(any(LibraryRequestDto.class));
    }

    @Test
    void findById() throws Exception{
        LibraryResponseDto dto = LibraryResponseDto.builder()
                .id(5L)
                .name("Central Library")
                .build();

        when(libraryService.findById(5L)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/library/find/{id}", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5L))
                .andExpect(jsonPath("$.name").value("Central Library"));

        verify(libraryService).findById(5L);
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void findAll() throws Exception{
        LibraryResponseDto l1 = LibraryResponseDto.builder().id(1L).name("Ganjlik mall").build();
        LibraryResponseDto l2 = LibraryResponseDto.builder().id(2L).name("Central Library").build();

        when(libraryService.findAll()).thenReturn(List.of(l1, l2));

        mockMvc.perform(get("/api/v1/library/find-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Ganjlik mall"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Central Library"));

        verify(libraryService).findAll();
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void findLibraryByAuthorName() throws Exception{
        LibraryResponseDto d = LibraryResponseDto.builder()
                .id(7L)
                .name("Ganjlik mall")
                .build();

        when(libraryService.findLibraryByAuthorName("Rauf")).thenReturn(List.of(d));

        mockMvc.perform(get("/api/v1/library/find/name/{authorName}", "Rauf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7L))
                .andExpect(jsonPath("$[0].name").value("Ganjlik mall"));

        verify(libraryService).findLibraryByAuthorName("Rauf");
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void updateLibrary() throws Exception{
        long id = 5L;
        when(libraryService.updateLibrary(eq(id), any(LibraryRequestDto.class))).thenReturn(createResp);

        mockMvc.perform(put("/api/v1/library/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Ganjlik mall"));

        verify(libraryService, times(1)).updateLibrary(eq(id), any(LibraryRequestDto.class));
    }

    @Test
    void findLibraryByName()throws Exception {
        LibraryResponseDto dto = LibraryResponseDto.builder()
                .id(12L)
                .name("City Library")
                .build();

        when(libraryService.findLibraryByName("City Library")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/library/{name}", "City Library"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12L))
                .andExpect(jsonPath("$.name").value("City Library"));

        verify(libraryService).findLibraryByName("City Library");
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void deleteLibraryById() throws Exception{
        doNothing().when(libraryService).deleteLibrary(9L);

        mockMvc.perform(delete("/api/v1/library/{id}", 9L))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(libraryService).deleteLibrary(9L);
        verifyNoMoreInteractions(libraryService);
    }
}