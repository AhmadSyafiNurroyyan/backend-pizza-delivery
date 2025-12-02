package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
  List<Order> findByUser_IdAkunOrderByTanggalPesanDesc(Long userId);

  List<Order> findByStatusPesananOrderByTanggalPesanAsc(OrderStatus statusPesanan);

  List<Order> findByStatusPesanan(OrderStatus statusPesanan);

  // For staff dashboard - get orders by outlet
  List<Order> findByOutlet_IdOutlet(Long outletId);

  List<Order> findByOutlet_IdOutletAndStatusPesanan(Long outletId, OrderStatus statusPesanan);
}
