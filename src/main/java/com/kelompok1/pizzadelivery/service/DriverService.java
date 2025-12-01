package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.CompleteDeliveryRequest;
import com.kelompok1.pizzadelivery.dto.response.CompleteDeliveryResponse;
import com.kelompok1.pizzadelivery.dto.response.DeliveryTaskResponse;
import com.kelompok1.pizzadelivery.dto.response.PickupResponse;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DriverService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;

  public List<DeliveryTaskResponse> getDeliveryTasks() {
    List<Order> orders = orderRepository.findByStatusPesanan(OrderStatus.DIKIRIM);

    return orders.stream()
        .map(order -> DeliveryTaskResponse.builder()
            .idPesanan(order.getIdPesanan())
            .statusPesanan(order.getStatusPesanan().name())
            .idOutlet(order.getOutlet().getIdOutlet())
            .alamatKirim(order.getAlamatKirim())
            .catatan(order.getCatatan())
            .metodeBayar(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : null)
            .build())
        .collect(Collectors.toList());
  }

  @Transactional
  public PickupResponse pickupOrder(Long orderId, String driverEmail) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    User driver = userRepository.findByEmail(driverEmail)
        .orElseThrow(() -> new RuntimeException("Driver tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DIKIRIM) {
      throw new RuntimeException("Pesanan tidak siap untuk diambil");
    }

    order.setDriver(driver);
    order.setStatusPesanan(OrderStatus.DALAM_PERJALANAN);
    Order savedOrder = orderRepository.save(order);

    return PickupResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idDriver(driver.getIdAkun())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .build();
  }

  @Transactional
  public CompleteDeliveryResponse completeDelivery(Long orderId, CompleteDeliveryRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DALAM_PERJALANAN) {
      throw new RuntimeException("Pesanan tidak dalam perjalanan");
    }

    order.setStatusPesanan(OrderStatus.SELESAI);
    order.setCatatanDriver(request.getCatatanDriver());
    order.setWaktuSelesai(LocalDateTime.now());
    order.setOpsiUlasan(true); // Enable review option
    Order savedOrder = orderRepository.save(order);

    return CompleteDeliveryResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .waktuSelesai(savedOrder.getWaktuSelesai())
        .build();
  }
}
