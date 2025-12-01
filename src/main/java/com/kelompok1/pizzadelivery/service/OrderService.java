package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.OrderRequest;
import com.kelompok1.pizzadelivery.dto.request.PaymentRequest;
import com.kelompok1.pizzadelivery.dto.response.OrderHistoryResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderResponse;
import com.kelompok1.pizzadelivery.entity.*;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;
  private final OutletRepository outletRepository;
  private final PizzaRepository pizzaRepository;
  private final OrderItemRepository orderItemRepository;

  @Transactional
  public OrderResponse createOrder(OrderRequest request, String userEmail) {
    // Get user
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    // Get outlet
    Outlet outlet = outletRepository.findById(request.getIdOutlet())
        .orElseThrow(() -> new RuntimeException("Outlet tidak ditemukan"));

    // Create order
    Order order = new Order();
    order.setUser(user);
    order.setOutlet(outlet);
    order.setAlamatKirim(request.getAlamatKirim());
    order.setCatatan(request.getCatatan());
    order.setStatusPesanan(OrderStatus.PENDING);
    order.setTanggalPesan(LocalDateTime.now());

    // Calculate total
    double totalHarga = 0.0;
    for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
      Pizza pizza = pizzaRepository.findById(itemReq.getIdMenu())
          .orElseThrow(() -> new RuntimeException("Menu tidak ditemukan"));
      totalHarga += pizza.getHarga() * itemReq.getJumlah();
    }
    order.setTotalHarga(totalHarga);

    Order savedOrder = orderRepository.save(order);

    // Create order items
    for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
      Pizza pizza = pizzaRepository.findById(itemReq.getIdMenu())
          .orElseThrow(() -> new RuntimeException("Menu tidak ditemukan"));

      OrderItem orderItem = new OrderItem();
      orderItem.setOrder(savedOrder);
      orderItem.setPizza(pizza);
      orderItem.setQuantity(itemReq.getJumlah());
      orderItem.setPrice(pizza.getHarga());
      orderItemRepository.save(orderItem);
    }

    return OrderResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idAkun(user.getIdAkun())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .alamatKirim(savedOrder.getAlamatKirim())
        .totalHarga(savedOrder.getTotalHarga())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .idOutlet(outlet.getIdOutlet())
        .catatan(savedOrder.getCatatan())
        .build();
  }

  @Transactional
  public OrderResponse processPayment(Long orderId, PaymentRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.PENDING) {
      throw new RuntimeException("Pesanan sudah dibayar atau tidak valid");
    }

    order.setMetodeBayar(request.getMetodeBayar());
    // Payment success, keep status as PENDING waiting for staff to process
    Order savedOrder = orderRepository.save(order);

    return OrderResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idAkun(savedOrder.getUser().getIdAkun())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .alamatKirim(savedOrder.getAlamatKirim())
        .totalHarga(savedOrder.getTotalHarga())
        .metodeBayar(savedOrder.getMetodeBayar())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .idOutlet(savedOrder.getOutlet().getIdOutlet())
        .catatan(savedOrder.getCatatan())
        .build();
  }

  public List<OrderHistoryResponse> getOrderHistory(String userEmail) {
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    List<Order> orders = orderRepository.findByUserIdOrderByTanggalPesanDesc(user.getIdAkun());

    return orders.stream()
        .map(order -> OrderHistoryResponse.builder()
            .idRiwayatPemesanan(order.getIdPesanan()) // Using order ID as history ID
            .idPesanan(order.getIdPesanan())
            .tanggalPemesanan(order.getTanggalPesan())
            .totalHarga(order.getTotalHarga())
            .statusPesanan(order.getStatusPesanan().name())
            .opsiUlasan(order.getOpsiUlasan() != null ? order.getOpsiUlasan() : false)
            .build())
        .collect(Collectors.toList());
  }
}
