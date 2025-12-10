package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
  List<OrderItem> findByOrder_IdPesanan(Long orderId);
}