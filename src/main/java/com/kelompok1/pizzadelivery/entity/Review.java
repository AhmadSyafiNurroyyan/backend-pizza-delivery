package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_ulasan")
  private Long idUlasan;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_pesanan", nullable = false)
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_akun", nullable = false)
  private User user;

  @Column(nullable = false)
  private Integer rating; // 1-5

  @Column(columnDefinition = "TEXT")
  private String komentar;

  @CreationTimestamp
  @Column(name = "tanggal_ulasan", updatable = false)
  private LocalDateTime tanggalUlasan;
}
