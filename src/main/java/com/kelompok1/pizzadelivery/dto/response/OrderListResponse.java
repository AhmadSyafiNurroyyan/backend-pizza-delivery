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
public class OrderListResponse {
  private Long idPesanan;
  private Long idAkun;
  private LocalDateTime tanggalPesan;
  private String alamatKirim;
  private Double totalHarga;
  private String statusPesanan;
  private String catatan;
}
