package az.ingress.libraryms.repository;

import az.ingress.libraryms.model.entity.Author;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author,Long> {
    @EntityGraph(attributePaths = "library")
    Optional<Author> findById(long id);
    @EntityGraph(attributePaths = "library")
    Optional<Author> findAuthorByFirstName(String firstName);
    @EntityGraph(attributePaths = "library")
    @Query("select distinct a from Author a")
    List<Author> findAllWithLibraries();

    @Override
    @EntityGraph(attributePaths = "library")
    List<Author> findAllById(Iterable<Long> longs);
}
