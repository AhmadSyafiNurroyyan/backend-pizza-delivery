package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderHistoryResponse {
  private Long idRiwayatPemesanan;
  private Long idPesanan;
  private String orderNumber;
  private String customerName;
  private LocalDateTime tanggalPemesanan;
  private Double totalHarga;
  private String statusPesanan;
  private Boolean opsiUlasan;
  private List<OrderItemResponse> items;
  private ReviewData ulasan; // Review data if exists

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ReviewData {
    private Long idUlasan;
    private Integer rating;
    private String komentar;
    private LocalDateTime tanggalUlasan;
  }
}
