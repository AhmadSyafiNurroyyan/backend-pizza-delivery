package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "outlets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Outlet {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_outlet")
  private Long idOutlet;

  @Column(name = "outlet_code", unique = true)
  private String outletCode;

  @Column(nullable = false)
  private String nama;

  @Column(nullable = false)
  private String address;

  @Column(nullable = false)
  private Double latitude;

  @Column(nullable = false)
  private Double longitude;

  private String phone;

  private String operatingHours; // e.g., "09:00 - 22:00"

  @Column(nullable = false)
  private Boolean active = true;
}
