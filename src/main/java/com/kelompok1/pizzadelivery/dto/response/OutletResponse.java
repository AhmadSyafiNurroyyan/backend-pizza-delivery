package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutletResponse {
  private Long idOutlet;
  private String outletCode;
  private String nama;
  private String address;
  private Double latitude;
  private Double longitude;
  private String phone;
  private String operatingHours;
  private Boolean active;
}
