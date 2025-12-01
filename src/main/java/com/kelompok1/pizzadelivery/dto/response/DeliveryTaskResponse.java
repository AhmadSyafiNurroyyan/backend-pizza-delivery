package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTaskResponse {
  private Long idPesanan;
  private String statusPesanan;
  private Long idOutlet;
  private String alamatKirim;
  private String catatan;
  private String metodeBayar;
}
