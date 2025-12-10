package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.CompleteDeliveryRequest;
import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.CompleteDeliveryResponse;
import com.kelompok1.pizzadelivery.dto.response.DeliveryTaskResponse;
import com.kelompok1.pizzadelivery.dto.response.PickupResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DriverController {

  private final DriverService driverService;

  // ===== ENDPOINT UNTUK UI FLUTTER DRIVER =====

  // GET AVAILABLE ORDERS (status SIAP_DIANTAR)
  @GetMapping("/driver/available")
  public ResponseEntity<?> getAvailableOrders(@RequestParam(required = false) String outletId) {
    try {
      System.out.println("🚚 [DRIVER API] Getting available orders, outletId: " + outletId);
      List<OrderListResponse> orders = driverService.getAvailableOrders(outletId);
      System.out.println("📦 [DRIVER API] Found " + orders.size() + " available orders");
      return ResponseEntity.ok(orders);
    } catch (Exception e) {
      System.err.println("❌ [DRIVER API] Error: " + e.getMessage());
      e.printStackTrace();
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Error: " + e.getMessage()));
    }
  }

  // GET ACTIVE DELIVERIES (status DALAM_PERJALANAN untuk driver ini)
  @GetMapping("/driver/active")
  public ResponseEntity<?> getActiveDeliveries(@RequestParam Long driverId) {
    try {
      System.out.println("🚚 [DRIVER API] Getting active deliveries for driver: " + driverId);
      List<OrderListResponse> orders = driverService.getActiveDeliveries(driverId);
      System.out.println("📦 [DRIVER API] Found " + orders.size() + " active deliveries");
      return ResponseEntity.ok(orders);
    } catch (Exception e) {
      System.err.println("❌ [DRIVER API] Error getting active deliveries: " + e.getMessage());
      e.printStackTrace();
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Error: " + e.getMessage()));
    }
  }

  // GET DELIVERY HISTORY (status SELESAI untuk driver ini)
  @GetMapping("/driver/history")
  public ResponseEntity<?> getDeliveryHistory(@RequestParam Long driverId) {
    try {
      System.out.println("📜 [DRIVER API] Getting delivery history for driver: " + driverId);
      List<OrderListResponse> orders = driverService.getDeliveryHistory(driverId);
      System.out.println("📦 [DRIVER API] Found " + orders.size() + " completed deliveries");
      return ResponseEntity.ok(orders);
    } catch (Exception e) {
      System.err.println("❌ [DRIVER API] Error getting delivery history: " + e.getMessage());
      e.printStackTrace();
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Error: " + e.getMessage()));
    }
  }

  // ACCEPT ORDER (assign driver + update status ke DALAM_PERJALANAN)
  @PutMapping("/driver/{orderId}/accept")
  public ResponseEntity<ApiResponseV2<OrderListResponse>> acceptOrder(
      @PathVariable Long orderId,
      @RequestParam Long driverId) {
    try {
      OrderListResponse response = driverService.acceptOrder(orderId, driverId);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pesanan berhasil diterima", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal menerima pesanan: " + e.getMessage()));
    }
  }

  // COMPLETE DELIVERY (update status ke SELESAI)
  @PutMapping("/driver/{orderId}/complete")
  public ResponseEntity<ApiResponseV2<OrderListResponse>> completeDeliveryDriver(@PathVariable Long orderId) {
    try {
      OrderListResponse response = driverService.completeDeliveryDriver(orderId);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pesanan berhasil diselesaikan", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal menyelesaikan pesanan: " + e.getMessage()));
    }
  }

  // ===== ENDPOINT LAMA (backward compatibility) =====

  @GetMapping("/delivery")
  public ResponseEntity<ApiResponseV2<List<DeliveryTaskResponse>>> getDeliveryTasks() {
    try {
      List<DeliveryTaskResponse> tasks = driverService.getDeliveryTasks();
      return ResponseEntity.ok(ApiResponseV2.sukses("Berhasil mendapatkan tugas pengiriman", tasks));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mendapatkan tugas pengiriman: " + e.getMessage()));
    }
  }

  @PatchMapping("/{idPesanan}/pickup")
  public ResponseEntity<ApiResponseV2<PickupResponse>> pickupOrder(
      @PathVariable Long idPesanan,
      Authentication authentication) {
    try {
      String email = authentication.getName();
      PickupResponse response = driverService.pickupOrder(idPesanan, email);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pesanan berhasil diambil", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mengambil pesanan: " + e.getMessage()));
    }
  }

  @PatchMapping("/{idPesanan}/complete")
  public ResponseEntity<ApiResponseV2<CompleteDeliveryResponse>> completeDelivery(
      @PathVariable Long idPesanan,
      @Valid @RequestBody CompleteDeliveryRequest request) {
    try {
      CompleteDeliveryResponse response = driverService.completeDelivery(idPesanan, request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Pengiriman berhasil diselesaikan", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal menyelesaikan pengiriman: " + e.getMessage()));
    }
  }
}
