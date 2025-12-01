package com.kelompok1.pizzadelivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
  @NotNull(message = "ID outlet wajib diisi")
  private Long idOutlet;

  @NotBlank(message = "Alamat kirim wajib diisi")
  private String alamatKirim;

  private String catatan;

  @NotNull(message = "Items wajib diisi")
  private List<OrderItemRequest> items;

  @Data
  public static class OrderItemRequest {
    @NotNull(message = "ID menu wajib diisi")
    private Long idMenu;

    @NotNull(message = "Jumlah wajib diisi")
    private Integer jumlah;
  }
}
