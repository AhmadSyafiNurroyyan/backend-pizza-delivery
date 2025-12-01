package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentRequest {
  @NotBlank(message = "Metode bayar wajib diisi")
  private String metodeBayar; // "tunai", "transfer", "credit_card", "e_wallet"
}
