package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.StaffLoginRequest;
import com.kelompok1.pizzadelivery.dto.request.UpdateOrderStatusRequest;
import com.kelompok1.pizzadelivery.dto.response.StaffLoginResponse;
import com.kelompok1.pizzadelivery.dto.response.StaffOrderItemResponse;
import com.kelompok1.pizzadelivery.dto.response.StaffOrderResponse;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.entity.OrderItem;
import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.enums.UserRole;
import com.kelompok1.pizzadelivery.exception.BadRequestException;
import com.kelompok1.pizzadelivery.exception.UnauthorizedException;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffControllerV2 {

  private final UserRepository userRepository;
  private final OrderRepository orderRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Staff Login - Username based (extracted from email)
   * POST /api/staff/login
   * Body: { "username": "staff.dinoyo1", "password": "123456" }
   */
  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody StaffLoginRequest request) {
    // Find user by email pattern (username@pizzadelivery.com)
    String emailPattern = request.getUsername() + "@pizzadelivery.com";
    User staff = userRepository.findByEmail(emailPattern)
        .orElseThrow(() -> new UnauthorizedException("Username atau password salah"));

    // Verify role is STAFF
    if (staff.getRole() != UserRole.STAFF) {
      throw new UnauthorizedException("Akses ditolak. Hanya staff yang bisa login.");
    }

    // Verify password
    if (!passwordEncoder.matches(request.getPassword(), staff.getPassword())) {
      throw new UnauthorizedException("Username atau password salah");
    }

    // Verify staff has outlet assigned
    if (staff.getOutlet() == null) {
      throw new BadRequestException("Staff belum di-assign ke outlet");
    }

    // Build response
    StaffLoginResponse response = StaffLoginResponse.builder()
        .id(staff.getIdAkun())
        .fullName(staff.getNama())
        .username(request.getUsername())
        .outletId(staff.getOutlet().getIdOutlet())
        .outletName(staff.getOutlet().getNama())
        .outletCode(staff.getOutlet().getOutletCode())
        .build();

    return ResponseEntity.ok(response);
  }

  /**
   * Get Orders by Outlet (for staff dashboard)
   * GET /api/staff/orders?outletId=1&status=pending
   */
  @GetMapping("/orders")
  public ResponseEntity<?> getOrdersByOutlet(
      @RequestParam Long outletId,
      @RequestParam(required = false) String status) {

    List<Order> orders;
    if (status != null && !status.isEmpty()) {
      try {
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        orders = orderRepository.findByOutlet_IdOutletAndStatusPesanan(outletId, orderStatus);
      } catch (IllegalArgumentException e) {
        throw new BadRequestException("Status tidak valid: " + status);
      }
    } else {
      orders = orderRepository.findByOutlet_IdOutlet(outletId);
    }

    List<StaffOrderResponse> response = orders.stream()
        .map(this::mapToStaffOrderResponse)
        .collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }

  /**
   * Update Order Status
   * PUT /api/staff/orders/{orderId}/status
   * Body: { "status": "accepted" }
   */
  @PutMapping("/orders/{orderId}/status")
  public ResponseEntity<?> updateOrderStatus(
      @PathVariable Long orderId,
      @RequestBody UpdateOrderStatusRequest request) {

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new BadRequestException("Pesanan tidak ditemukan"));

    // Map status string to enum
    OrderStatus newStatus;
    try {
      newStatus = mapStatusToEnum(request.getStatus());
    } catch (IllegalArgumentException e) {
      throw new BadRequestException("Status tidak valid: " + request.getStatus());
    }

    order.setStatusPesanan(newStatus);
    orderRepository.save(order);

    Map<String, Object> response = new HashMap<>();
    response.put("message", "Status pesanan berhasil diupdate");
    response.put("orderId", orderId);
    response.put("newStatus", newStatus.name());

    return ResponseEntity.ok(response);
  }

  /**
   * Get Sales Report (for dashboard)
   * GET /api/staff/reports/sales?outletId=1&period=today
   */
  @GetMapping("/reports/sales")
  public ResponseEntity<?> getSalesReport(
      @RequestParam Long outletId,
      @RequestParam(defaultValue = "today") String period) {

    // Get completed orders for outlet
    List<Order> completedOrders = orderRepository.findByOutlet_IdOutletAndStatusPesanan(
        outletId, OrderStatus.SELESAI);

    double totalSales = completedOrders.stream()
        .mapToDouble(Order::getTotalHarga)
        .sum();

    long totalOrders = completedOrders.size();

    Map<String, Object> response = new HashMap<>();
    response.put("outletId", outletId);
    response.put("period", period);
    response.put("totalOrders", totalOrders);
    response.put("totalSales", totalSales);

    return ResponseEntity.ok(response);
  }

  // ============================================
  // Helper Methods
  // ============================================

  private StaffOrderResponse mapToStaffOrderResponse(Order order) {
    List<StaffOrderItemResponse> items = order.getOrderItems().stream()
        .map(this::mapToStaffOrderItemResponse)
        .collect(Collectors.toList());

    return StaffOrderResponse.builder()
        .id(order.getIdPesanan())
        .orderCode(order.getOrderNumber())
        .customerName(order.getUser().getNama())
        .paymentMethod(order.getMetodeBayar().name())
        .totalAmount(order.getTotalHarga())
        .status(order.getStatusPesanan().name())
        .createdAt(order.getTanggalPesan())
        .items(items)
        .build();
  }

  private StaffOrderItemResponse mapToStaffOrderItemResponse(OrderItem item) {
    return StaffOrderItemResponse.builder()
        .id(item.getId())
        .menuName(item.getMenuName() != null ? item.getMenuName() : item.getPizza().getNamaMenu())
        .quantity(item.getQuantity())
        .size(item.getSize().getName())
        .crustType(item.getCrust().getName())
        .specialNotes(item.getSpecialInstructions())
        .pricePerItem(item.getPricePerItem())
        .subtotal(item.getSubtotal())
        .build();
  }

  private OrderStatus mapStatusToEnum(String status) {
    return switch (status.toLowerCase()) {
      case "pending" -> OrderStatus.PENDING;
      case "accepted", "diproses" -> OrderStatus.DIPROSES;
      case "processing", "siap_diantar" -> OrderStatus.SIAP_DIANTAR;
      case "delivering", "dikirim", "dalam_perjalanan" -> OrderStatus.DALAM_PERJALANAN;
      case "completed", "selesai" -> OrderStatus.SELESAI;
      case "cancelled", "dibatalkan" -> OrderStatus.DIBATALKAN;
      default -> throw new IllegalArgumentException("Unknown status: " + status);
    };
  }
}
