package com.foodapp.menuservice.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "menu_items")
@Getter @Setter @NoArgsConstructor
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
    private String category;
    @Column(precision = 10, scale = 2)
    private BigDecimal price;
    private Integer quantityGrams;
    private String imageUrl;
    private boolean available = true;
}