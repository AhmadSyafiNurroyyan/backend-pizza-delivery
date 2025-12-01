package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
  @NotBlank(message = "Email wajib diisi")
  @Email(message = "Format email tidak valid")
  private String email;
}
