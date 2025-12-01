package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "pizzas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pizza {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_menu")
  private Long idMenu;

  @Column(name = "nama_menu", nullable = false)
  private String namaMenu;

  @Column(columnDefinition = "TEXT")
  private String deskripsi;

  @Column(nullable = false)
  private Double harga;

  private String gambar;

  private String kategori;

  @Column(nullable = false)
  private Integer stok = 0;

  @Column(nullable = false)
  private String status = "tersedia";

  private Double rating;

  @CreationTimestamp
  @Column(updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;
}
