package com.hackerrank.sample.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable //Crea tabla relacional
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Picture {

    private String url;
    private String secureUrl;
    private Integer size;
    private Integer maxSize;
}
