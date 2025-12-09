package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

  @NotBlank(message = "Email harus diisi")
  @Email(message = "Format email tidak valid")
  private String email;

  @NotBlank(message = "Password baru harus diisi")
  @Size(min = 6, message = "Password minimal 6 karakter")
  private String passwordBaru;

  @NotBlank(message = "Konfirmasi password harus diisi")
  private String konfirmasiPassword;
}
