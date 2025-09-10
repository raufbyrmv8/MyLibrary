package az.ingress.libraryms.model.entity;

import az.ingress.common.entity.AbstractEntity;
import az.ingress.libraryms.model.enums.CurrencyCode;
import az.ingress.libraryms.model.enums.Genre;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@DynamicUpdate
public class Book extends AbstractEntity {
    String name;
    @ManyToOne
    Author author;
    @ManyToMany
    Set<Library> libraries;
    @Enumerated(EnumType.STRING)
    Genre genre;
    @Column(precision = 19, scale = 2)
    @DecimalMin("0.00")
    BigDecimal price;
    @Enumerated(EnumType.STRING)
    CurrencyCode currency = CurrencyCode.AZN;
}
