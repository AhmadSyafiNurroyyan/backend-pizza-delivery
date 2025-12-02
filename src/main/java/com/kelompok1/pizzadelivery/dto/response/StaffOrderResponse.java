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
public class StaffOrderResponse {
  private Long id;
  private String orderCode;
  private String customerName;
  private String paymentMethod;
  private Double totalAmount;
  private String status;
  private LocalDateTime createdAt;
  private List<StaffOrderItemResponse> items;
}
