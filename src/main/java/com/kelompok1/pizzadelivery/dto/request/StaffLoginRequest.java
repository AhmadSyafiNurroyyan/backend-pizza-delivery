package com.kelompok1.pizzadelivery.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffLoginRequest {
  private String username; // Extract from email: staff.dinoyo1@pizzadelivery.com -> staff.dinoyo1
  private String password; // Plain password
}
