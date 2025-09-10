package az.ingress.libraryms.model.entity;

import az.ingress.common.entity.AbstractEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Author extends AbstractEntity {
    String firstName;
    String lastName;
    String email;
    String age;
    String nationality;
    @ManyToMany
    Set<Library> library;
}
