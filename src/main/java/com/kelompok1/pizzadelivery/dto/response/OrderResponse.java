package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
  private Long idPesanan;
  private Long idAkun;
  private LocalDateTime tanggalPesan;
  private String alamatKirim;
  private Double totalHarga;
  private String metodeBayar;
  private String statusPesanan;
  private Long idOutlet;
  private String catatan;
}
