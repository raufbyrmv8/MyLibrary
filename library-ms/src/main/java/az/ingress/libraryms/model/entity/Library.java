package az.ingress.libraryms.model.entity;

import az.ingress.common.entity.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@ToString
public class Library extends AbstractEntity {
    @Column(unique = true)
    String name;
}
