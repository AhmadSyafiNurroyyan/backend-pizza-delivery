package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateStatusRequest {
  @NotBlank(message = "Status pesanan wajib diisi")
  private String statusPesanan; // "diproses", "dikirim", etc
}
