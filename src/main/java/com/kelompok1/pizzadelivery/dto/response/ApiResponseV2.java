package com.kelompok1.pizzadelivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseV2<T> {
  private String status; // "sukses" atau "gagal"
  private String pesan;
  private T data;
  private String token;

  public static <T> ApiResponseV2<T> sukses(String pesan, T data) {
    return ApiResponseV2.<T>builder()
        .status("sukses")
        .pesan(pesan)
        .data(data)
        .build();
  }

  public static <T> ApiResponseV2<T> suksesWithToken(String pesan, T data, String token) {
    return ApiResponseV2.<T>builder()
        .status("sukses")
        .pesan(pesan)
        .data(data)
        .token(token)
        .build();
  }

  public static <T> ApiResponseV2<T> gagal(String pesan) {
    return ApiResponseV2.<T>builder()
        .status("gagal")
        .pesan(pesan)
        .build();
  }
}
