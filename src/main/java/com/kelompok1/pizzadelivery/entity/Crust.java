package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "crusts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Crust {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name; // Thin, Regular, Thick, Stuffed

  @Column(nullable = false)
  private Double additionalPrice;

  private String description;
}
