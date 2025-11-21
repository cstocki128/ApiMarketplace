package com.hackerrank.sample.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews",
    indexes = {
        @Index(name = "idx_reviews_item_id", columnList = "item_id"),
        @Index(name = "idx_reviews_reviewer_id", columnList = "reviewer_id"),
        @Index(name = "idx_reviews_item_reviewer", columnList = "item_id, reviewer_id")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review { //Se limita los reviews a unicamente estar asociados al item y a un usuario.
                      //Ya que sino se debería crear la funcionalidad de "VENTA" que se escapa al alcance.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;


    @Column(nullable = false)
    private Integer rating;

    @Column(length = 2000)
    private String comment;

    private String title;

    @CreatedDate
    private LocalDateTime createdAt;

    private Integer likes;

    private Integer dislikes;

    @Version  // clave para ETags
    @Column(name = "version", nullable = false)
    private Long version = 0L;  //Valor por defecto 0
}
