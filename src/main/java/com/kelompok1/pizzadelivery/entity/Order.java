package com.kelompok1.pizzadelivery.entity;

import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_pesanan")
  private Long idPesanan;

  @Column(unique = true, nullable = false, length = 50)
  private String orderNumber; // Generate unique order number

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_akun", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_outlet", nullable = false)
  private Outlet outlet;

  @Column(name = "customer_name")
  private String customerName; // Denormalized for staff frontend

  @Column(name = "alamat_kirim", nullable = false, columnDefinition = "TEXT")
  private String alamatKirim;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> orderItems = new ArrayList<>();

  @Enumerated(EnumType.STRING)
  @Column(name = "status_pesanan", nullable = false)
  private OrderStatus statusPesanan = OrderStatus.PENDING;

  @Enumerated(EnumType.STRING)
  @Column(name = "metode_bayar")
  private PaymentMethod metodeBayar;

  @Column(name = "total_harga", nullable = false)
  private Double totalHarga;

  private String catatan;

  @Column(name = "catatan_driver")
  private String catatanDriver;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_driver")
  private User driver;

  @CreationTimestamp
  @Column(name = "tanggal_pesan", updatable = false)
  private LocalDateTime tanggalPesan;

  @Column(name = "waktu_selesai")
  private LocalDateTime waktuSelesai;

  @Column(name = "opsi_ulasan")
  private Boolean opsiUlasan = false;
}
