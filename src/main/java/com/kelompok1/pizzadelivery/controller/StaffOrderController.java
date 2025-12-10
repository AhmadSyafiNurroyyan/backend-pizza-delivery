package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderStatusResponse;
import com.kelompok1.pizzadelivery.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StaffOrderController {

  private final StaffService staffService;

  /**
   * GET /api/orders/staff/pending?outletId=1
   * Endpoint untuk staff dapur melihat pesanan outlet mereka
   * (Status: PENDING, DIPROSES, SIAP_DIANTAR)
   */
  @GetMapping("/staff/pending")
  public ResponseEntity<List<OrderListResponse>> getPendingOrders(
      @RequestParam(required = false) Long outletId) {
    try {
      System.out.println("🔍 [STAFF DASHBOARD] Getting pending orders for outletId: " + outletId);
      List<OrderListResponse> orders = staffService.getActiveOrdersWithItems(outletId);
      System.out.println("📦 [STAFF DASHBOARD] Found " + orders.size() + " orders");
      
      if (!orders.isEmpty()) {
        System.out.println("📋 [STAFF DASHBOARD] First order: ID=" + orders.get(0).getId() + 
                         ", Customer=" + orders.get(0).getCustomer() + 
                         ", Status=" + orders.get(0).getStatus() +
                         ", Items=" + (orders.get(0).getItems() != null ? orders.get(0).getItems().size() : 0));
      }
      
      return ResponseEntity.ok(orders);
    } catch (Exception e) {
      System.err.println("❌ [STAFF DASHBOARD] Error: " + e.getMessage());
      e.printStackTrace();
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * PUT /api/orders/{orderId}/status/staff?status=DIPROSES
   * Endpoint untuk staff dapur mengubah status pesanan
   */
  @PutMapping("/{orderId}/status/staff")
  public ResponseEntity<ApiResponseV2<OrderStatusResponse>> updateOrderStatus(
      @PathVariable Long orderId,
      @RequestParam String status) {
    try {
      OrderStatusResponse response = staffService.updateOrderStatusByString(orderId, status);
      return ResponseEntity.ok(ApiResponseV2.sukses("Status berhasil diupdate", response));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal update status: " + e.getMessage()));
    }
  }
}
