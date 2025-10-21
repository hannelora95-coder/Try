package entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Book JPA entity mapped to table "books".
 *
 * Fields:
 * - id: Integer primary key (auto-generated)
 * - title: String, max 255 chars, required
 * - author: String, max 255 chars, required
 * - publishedAt: LocalDate, optional
 * - pages: Integer, optional
 * - price: BigDecimal(precision=10, scale=2), optional
 * - stockStatus: enum persisted as STRING
 *
 * equals/hashCode are based on the primary key (id) via Lombok's @EqualsAndHashCode.Include.
 */
@Data
@Entity
@Table(name = "books")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @Column(length = 255, nullable = false)
    private String title;

    @Column(length = 255, nullable = false)
    private String author;

    private LocalDate publishedAt;

    private Integer pages;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private StockStatus stockStatus;
}