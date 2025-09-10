package az.ingress.libraryms.repository;

import az.ingress.libraryms.model.entity.Library;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibraryRepository extends JpaRepository<Library,Long> {
    Optional<Library> findById(long id);
    Optional<Library> findByName(String name);
}
