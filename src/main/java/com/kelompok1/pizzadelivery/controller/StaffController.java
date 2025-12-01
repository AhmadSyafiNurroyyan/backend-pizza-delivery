package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.UpdateStatusRequest;
import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderStatusResponse;
import com.kelompok1.pizzadelivery.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StaffController {

  private final StaffService staffService;

  @GetMapping("/list")
  public ResponseEntity<ApiResponseV2<List<OrderListResponse>>> listPendingOrders() {
    try {
      List<OrderListResponse> orders = staffService.listPendingOrders();
      return ResponseEntity.ok(ApiResponseV2.sukses("Berhasil mendapatkan daftar pesanan", orders));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mendapatkan daftar pesanan: " + e.getMessage()));
    }
  }

  // ENDPOINT UNTUK UI STAFF (GET dengan detail items)
  @GetMapping("/staff/pending")
  public ResponseEntity<List<OrderListResponse>> getStaffPendingOrders() {
    try {
      List<OrderListResponse> orders = staffService.getActiveOrdersWithItems();
      return ResponseEntity.ok(orders);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  // UPDATE STATUS UNTUK UI STAFF (PUT dengan query param)
  @PutMapping("/{idPesanan}/status/staff")
  public ResponseEntity<ApiResponseV2<OrderStatusResponse>> updateOrderStatusStaff(
      @PathVariable Long idPesanan,
      @RequestParam String status) {
    try {
      OrderStatusResponse response = staffService.updateOrderStatusByString(idPesanan, status);
      return ResponseEntity.ok(ApiResponseV2.sukses("Status pesanan berhasil diupdate", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal update status pesanan: " + e.getMessage()));
    }
  }

  @PatchMapping("/{idPesanan}/status")
  public ResponseEntity<ApiResponseV2<OrderStatusResponse>> updateOrderStatus(
      @PathVariable Long idPesanan,
      @Valid @RequestBody UpdateStatusRequest request) {
    try {
      OrderStatusResponse response = staffService.updateOrderStatus(idPesanan, request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Status pesanan berhasil diupdate", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal update status pesanan: " + e.getMessage()));
    }
  }
}
