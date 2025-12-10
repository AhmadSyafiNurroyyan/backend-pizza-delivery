package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
  private Long id;
  private String menuName;
  private String sizeName;
  private String crustType;
  private Integer quantity;
  private Double price;
  private String imageUrl;
  private String specialNotes;
}
