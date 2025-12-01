package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequestV2 {
  @NotBlank(message = "Nama wajib diisi")
  private String nama;

  @NotBlank(message = "Email wajib diisi")
  @Email(message = "Format email tidak valid")
  private String email;

  @NotBlank(message = "Password wajib diisi")
  @Size(min = 8, message = "password harus 8 karakter")
  private String password;

  @NotBlank(message = "Nomor HP wajib diisi")
  private String noHp;

  @NotBlank(message = "Role wajib diisi")
  private String role; // "pelanggan", "staff", "driver"
}
