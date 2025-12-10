package com.kelompok1.pizzadelivery.entity;

import com.kelompok1.pizzadelivery.enums.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_akun")
  private Long idAkun;

  @Column(nullable = false)
  private String nama;

  @Column(unique = true)
  private String username;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String password;

  @Column(name = "no_hp", unique = true)
  private String noHp;

  @Column(name = "dob")
  private String dob; // Date of birth (tanggal lahir)

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private UserRole role = UserRole.USER;

  @Column(name = "outlet_id")
  private Long outletId;

  private String profileImage;

  @Column(nullable = false)
  private Boolean active = true;

  @Column(name = "reset_token")
  private String resetToken;

  @Column(name = "reset_token_expiry")
  private LocalDateTime resetTokenExpiry;

  @CreationTimestamp
  @Column(updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;

  // Method untuk Spring Security dan backward compatibility
  public String getUsername() {
    // Prioritas: username -> email (fallback untuk USER/DRIVER)
    return this.username != null ? this.username : this.email;
  }
}
