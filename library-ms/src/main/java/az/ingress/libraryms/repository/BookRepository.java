package az.ingress.libraryms.repository;

import az.ingress.libraryms.model.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book,Long> {
    @Override
    @EntityGraph(attributePaths = {"libraries", "author"})
    Optional<Book> findById(Long aLong);

    @Override
    @EntityGraph(attributePaths = {"libraries", "author"})
    List<Book> findAll();

    @Override
    @EntityGraph(attributePaths = {"libraries", "author"})
    List<Book> findAllById(Iterable<Long> longs);

    @EntityGraph(attributePaths = {"libraries", "author"})
    Optional<Book> findTopByAuthorIdOrderByIdDesc(Long authorId);


    @EntityGraph(attributePaths = {"libraries", "author"})
    List<Book> findAllByAuthorIdOrderByIdDesc(Long authorId);
}
