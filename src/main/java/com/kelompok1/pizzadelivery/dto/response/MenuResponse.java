package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuResponse {
  private Long idMenu;
  private String namaMenu;
  private String deskripsi;
  private String kategori;
  private Double harga;
  private Integer stok;
  private String status;
  private String gambar;
}
