package com.hackerrank.sample.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Table(name = "items",
        indexes = { //Indices para mejorar aun mas la performance.
                @Index(name = "idx_items_condition", columnList = "condition"),
                @Index(name = "idx_items_status", columnList = "status"),
                @Index(name = "idx_items_price", columnList = "price"), //Puede servir para rangos de precios
                @Index(name = "idx_items_category", columnList = "category_id"),
                @Index(name = "idx_items_seller", columnList = "seller_id"),
                @Index(name = "idx_items_category_price", columnList = "category_id, price"), //compuestos para posibles consultas
                @Index(name = "idx_items_seller_status", columnList = "seller_id, status") //compuestos para posibles consultas
        })


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 5000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private ItemCondition condition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    private ItemStatus status;

    @ElementCollection //Crea tabla relacional
    @CollectionTable(name = "item_pictures", joinColumns = @JoinColumn(name = "item_id"))
    private List<Picture> pictures = new ArrayList<>();

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Attribute> attributes = new ArrayList<>();

    @Embedded //No crea tabla aparte
    private Shipping shipping;

    @Column(nullable = false)
    private Integer availableQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller; //Por cuestiones de simplicidad para el test asociamos cada item a un vendedor
                         //Ya que si no se debería implementar la funcionalidad de "Ventas" que se escapa del alcance.

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    @Version  // clave para ETags
    @Column(name = "version", nullable = false)
    private Long version = 0L;  //Valor por defecto 0

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

}
