package az.ingress.libraryms.service;

import az.ingress.libraryms.model.dto.LibraryRequestDto;
import az.ingress.libraryms.model.dto.LibraryResponseDto;
import az.ingress.libraryms.model.entity.Library;

import java.util.List;

public interface LibraryService {
    LibraryResponseDto createLibrary (LibraryRequestDto libraryRequestDto);
    LibraryResponseDto findById(long id);
    List<LibraryResponseDto> findLibraryByAuthorName(String firstName);
    List<LibraryResponseDto> findAll();
    LibraryResponseDto findLibraryByName(String name);
    LibraryResponseDto updateLibrary(long id, LibraryRequestDto libraryRequestDto);
    void deleteLibrary(long id);
}
