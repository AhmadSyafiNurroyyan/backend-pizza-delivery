package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.OrderRequest;
import com.kelompok1.pizzadelivery.dto.request.PaymentRequest;
import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.OrderHistoryResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderResponse;
import com.kelompok1.pizzadelivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomerOrderController {

  private final OrderService orderService;

  @PostMapping("/orders")
  public ResponseEntity<ApiResponseV2<OrderResponse>> createOrder(
      @Valid @RequestBody OrderRequest request,
      Authentication authentication) {
    try {
      String email = authentication.getName();
      OrderResponse response = orderService.createOrder(request, email);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pesanan berhasil dibuat", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal membuat pesanan: " + e.getMessage()));
    }
  }

  @PostMapping("/orders/{idPesanan}/payment")
  public ResponseEntity<ApiResponseV2<OrderResponse>> processPayment(
      @PathVariable Long idPesanan,
      @Valid @RequestBody PaymentRequest request) {
    try {
      OrderResponse response = orderService.processPayment(idPesanan, request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pembayaran berhasil", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Pembayaran gagal: " + e.getMessage()));
    }
  }

  @GetMapping("/me/orders")
  public ResponseEntity<ApiResponseV2<List<OrderHistoryResponse>>> getOrderHistory(Authentication authentication) {
    try {
      String email = authentication.getName();
      List<OrderHistoryResponse> history = orderService.getOrderHistory(email);
      return ResponseEntity.ok(ApiResponseV2.sukses("Berhasil mendapatkan riwayat pesanan", history));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mendapatkan riwayat pesanan: " + e.getMessage()));
    }
  }

  @PostMapping("/orders/{idPesanan}/cancel")
  public ResponseEntity<ApiResponseV2<OrderResponse>> cancelOrder(
      @PathVariable Long idPesanan,
      @RequestParam(required = false) String reason,
      Authentication authentication) {
    try {
      String email = authentication.getName();
      OrderResponse response = orderService.cancelOrder(idPesanan, email, reason);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pesanan berhasil dibatalkan", response));
    } catch (IllegalStateException e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal(e.getMessage()));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal membatalkan pesanan: " + e.getMessage()));
    }
  }
}
