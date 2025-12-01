package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequest {
  @NotBlank(message = "Token wajib diisi")
  private String token;

  @NotBlank(message = "Password baru wajib diisi")
  @Size(min = 8, message = "password harus 8 karakter")
  private String passwordBaru;
}
