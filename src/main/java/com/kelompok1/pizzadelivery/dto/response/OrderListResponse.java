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
public class OrderListResponse {
  // Field original (untuk backward compatibility)
  private Long idPesanan;
  private Long idAkun;
  private LocalDateTime tanggalPesan;
  private String alamatKirim;
  private Double totalHarga;
  private String statusPesanan;
  private String catatan;

  // Field baru untuk UI Staff (JavaScript expect naming seperti ini)
  private Long id;
  private String customer;
  private String customerName;
  private String namaPelanggan;
  private Double total;
  private Double totalAmount;
  private String status;
  private String paymentMethod;
  private String paymentType;
  private List<OrderItemDTO> items;

  // Inner class untuk Order Item Detail
  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class OrderItemDTO {
    private Long id;
    private String menuName;
    private String menu_name;
    private Integer quantity;
    private String size;
    private String crustType;
    private String crust_type;
    private String specialNotes;
    private String special_notes;
    private String imageUrl;
    private String image_url;
  }
}
