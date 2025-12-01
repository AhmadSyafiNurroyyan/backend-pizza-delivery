package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "toppings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Topping {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name; // Extra Cheese, Pepperoni, Mushroom, etc.

  @Column(nullable = false)
  private Double price;

  private String description;

  @Column(nullable = false)
  private Boolean available = true;
}
