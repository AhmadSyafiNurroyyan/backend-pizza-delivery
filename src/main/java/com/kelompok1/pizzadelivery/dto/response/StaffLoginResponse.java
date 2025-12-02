package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffLoginResponse {
  private Long id;
  private String fullName;
  private String username;
  private Long outletId;
  private String outletName;
  private String outletCode;
  private String token; // JWT token (optional, bisa pakai session)
}
