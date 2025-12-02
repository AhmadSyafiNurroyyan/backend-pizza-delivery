package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffOrderItemResponse {
  private Long id;
  private String menuName;
  private Integer quantity;
  private String size;
  private String crustType;
  private String specialNotes;
  private Double pricePerItem;
  private Double subtotal;
}
