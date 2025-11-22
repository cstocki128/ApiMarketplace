package com.hackerrank.sample.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User { //User simplificado para no escapar del alcance del test.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;  //Solo para efectos practicos del test se deja como String.

    private String firstName;

    private String lastName;

    @Column(nullable = false)
    private String role = "USER"; //Se deberia implementar mas de un rol, pero escapa al alcance

    @Embedded
    private Picture profilePicture;

    private String phone;

    @Version  // clave para ETags
    @Column(name = "version", nullable = false)
    private Long version = 0L;  //Valor por defecto 0

    // Relaciones
    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL)
    private List<Item> itemsForSale = new ArrayList<>();

    @OneToMany(mappedBy = "reviewer", cascade = CascadeType.ALL)
    private List<Review> reviewsWritten = new ArrayList<>();

    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return username;
    }
}

