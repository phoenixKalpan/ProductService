package org.phoenix13.productservice25.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

// No back-reference to products: it caused infinite JSON recursion and is not needed.
@Getter
@Setter
@Entity
public class Category extends BaseModel {
    @Column(unique = true, nullable = false)
    private String name;
    private String description;
}
