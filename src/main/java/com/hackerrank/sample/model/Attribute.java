package com.hackerrank.sample.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "attributes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false)
    private String attributeId;

    @Column(nullable = false)
    private String name;

    private String valueName;

    private String valueId;

    @ElementCollection
    @CollectionTable(name = "attribute_values", joinColumns = @JoinColumn(name = "attribute_id"))
    private List<AttributeValue> values = new ArrayList<>();
}
