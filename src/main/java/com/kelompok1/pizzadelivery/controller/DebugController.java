package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DebugController {

  private final OrderRepository orderRepository;

  /**
   * GET /api/debug/orders
   * Quick debug endpoint to check all orders in database
   */
  @GetMapping("/orders")
  public Map<String, Object> debugOrders() {
    Map<String, Object> result = new HashMap<>();
    
    try {
      List<Order> allOrders = orderRepository.findAll();
      result.put("totalOrders", allOrders.size());
      result.put("orders", allOrders.stream().map(o -> {
        Map<String, Object> orderInfo = new HashMap<>();
        orderInfo.put("id", o.getIdPesanan());
        orderInfo.put("orderNumber", o.getOrderNumber());
        orderInfo.put("customerName", o.getCustomerName());
        orderInfo.put("outletId", o.getOutlet() != null ? o.getOutlet().getIdOutlet() : null);
        orderInfo.put("status", o.getStatusPesanan());
        orderInfo.put("total", o.getTotalHarga());
        orderInfo.put("itemsCount", o.getOrderItems() != null ? o.getOrderItems().size() : 0);
        orderInfo.put("createdAt", o.getTanggalPesan());
        return orderInfo;
      }).toList());
      
      // Group by outlet
      Map<Long, Long> ordersByOutlet = new HashMap<>();
      for (Order order : allOrders) {
        Long outletId = order.getOutlet() != null ? order.getOutlet().getIdOutlet() : 0L;
        ordersByOutlet.put(outletId, ordersByOutlet.getOrDefault(outletId, 0L) + 1);
      }
      result.put("ordersByOutlet", ordersByOutlet);
      
      // Group by status
      Map<String, Long> ordersByStatus = new HashMap<>();
      for (Order order : allOrders) {
        String status = order.getStatusPesanan().toString();
        ordersByStatus.put(status, ordersByStatus.getOrDefault(status, 0L) + 1);
      }
      result.put("ordersByStatus", ordersByStatus);
      
    } catch (Exception e) {
      result.put("error", e.getMessage());
      e.printStackTrace();
    }
    
    return result;
  }
}
