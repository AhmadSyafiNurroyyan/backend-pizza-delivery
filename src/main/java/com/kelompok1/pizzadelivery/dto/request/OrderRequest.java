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
  
  private String metodeBayar; // Payment method (CASH, BANK_TRANSFER, E_WALLET, etc.)

  @NotNull(message = "Items wajib diisi")
  private List<OrderItemRequest> items;

  @Data
  public static class OrderItemRequest {
    @NotNull(message = "Pizza ID wajib diisi")
    private Long pizzaId;

    @NotNull(message = "Size ID wajib diisi")
    private Long sizeId;

    @NotNull(message = "Crust ID wajib diisi")
    private Long crustId;

    @NotNull(message = "Quantity wajib diisi")
    private Integer quantity;

    private List<Long> toppingIds; // Optional topping IDs

    private String specialInstructions; // Optional special instructions
  }
}
