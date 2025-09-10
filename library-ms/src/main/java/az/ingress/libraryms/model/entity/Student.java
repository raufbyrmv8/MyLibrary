package az.ingress.libraryms.model.entity;

import az.ingress.common.entity.AbstractEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Student extends AbstractEntity {
    String name;
    String age;
    String email;

    @ManyToMany
    Set<Book> bookSet;
    @ManyToMany
    Set<Author>authors;
}
