package az.ingress.libraryms.repository;

import az.ingress.libraryms.model.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student,Long> {
    @EntityGraph(attributePaths = {"authors", "bookSet"})
    Optional<Student> findGraphById(Long id);

    @EntityGraph(attributePaths = {"authors", "bookSet"})
    Optional<Student>findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"authors", "bookSet"})
    List<Student> findAll();
    @EntityGraph(attributePaths = {"authors", "bookSet"})
    Optional<Student> findStudentByBookSetId(long bookId);
    @EntityGraph(attributePaths = {"authors", "bookSet"})
    Optional<Student> findStudentByAuthorsId(long id);
}
