package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
  List<Order> findByUser_IdAkunOrderByTanggalPesanDesc(Long userId);

  // Custom query with JOIN FETCH to eager load orderItems collection
  @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems WHERE o.user.idAkun = :userId ORDER BY o.tanggalPesan DESC")
  List<Order> findByUserIdWithItems(@Param("userId") Long userId);

  List<Order> findByStatusPesananOrderByTanggalPesanAsc(OrderStatus statusPesanan);

  List<Order> findByStatusPesanan(OrderStatus statusPesanan);

  boolean existsByOrderNumber(String orderNumber);
}
