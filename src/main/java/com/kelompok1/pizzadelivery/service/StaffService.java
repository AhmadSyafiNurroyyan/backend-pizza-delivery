package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.UpdateStatusRequest;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderStatusResponse;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

  private final OrderRepository orderRepository;

  public List<OrderListResponse> listPendingOrders() {
    List<Order> orders = orderRepository.findByStatusPesananOrderByTanggalPesanAsc(OrderStatus.PENDING);

    return orders.stream()
        .map(order -> OrderListResponse.builder()
            .idPesanan(order.getIdPesanan())
            .idAkun(order.getUser().getIdAkun())
            .tanggalPesan(order.getTanggalPesan())
            .alamatKirim(order.getAlamatKirim())
            .totalHarga(order.getTotalHarga())
            .statusPesanan(order.getStatusPesanan().name())
            .catatan(order.getCatatan())
            .build())
        .collect(Collectors.toList());
  }

  @Transactional
  public OrderStatusResponse updateOrderStatus(Long orderId, UpdateStatusRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    OrderStatus newStatus = OrderStatus.valueOf(request.getStatusPesanan());

    // Validate status transitions
    if (order.getStatusPesanan() == OrderStatus.PENDING && newStatus == OrderStatus.DIPROSES) {
      order.setStatusPesanan(newStatus);
    } else if (order.getStatusPesanan() == OrderStatus.DIPROSES && newStatus == OrderStatus.DIKIRIM) {
      order.setStatusPesanan(newStatus);
    } else {
      throw new RuntimeException("Transisi status tidak valid");
    }

    Order savedOrder = orderRepository.save(order);

    return OrderStatusResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .totalHarga(savedOrder.getTotalHarga())
        .build();
  }
}
