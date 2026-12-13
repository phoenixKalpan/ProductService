package org.phoenix13.productservice25.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class Product extends BaseModel {
    @Column(nullable = false)
    private String name;
    @Column(length = 2000)
    private String description;
    private String imageUrl;
    // BigDecimal, not int/double: money must not lose precision.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    // No cascade: deleting a product must never delete its category.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;
}
