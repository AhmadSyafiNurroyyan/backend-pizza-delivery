package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
  private Long idAkun;
  private String nama;
  private String username; // Untuk staff login
  private String email;
  private String noHp; // Nomor HP user
  private String dob; // Tanggal lahir
  private String role;
  private Long outletId; // Untuk staff (tahu outlet mana)
}
