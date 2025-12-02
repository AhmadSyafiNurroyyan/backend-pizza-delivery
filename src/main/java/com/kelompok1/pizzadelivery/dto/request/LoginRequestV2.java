package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestV2 {

  @NotBlank(message = "Email/Username harus diisi")
  // Tidak pakai @Email karena field ini bisa username atau email
  private String email;

  @NotBlank(message = "Password harus diisi")
  private String password;
}
