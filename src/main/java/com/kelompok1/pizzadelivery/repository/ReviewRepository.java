package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
  List<Review> findByUser_IdAkun(Long userId);

  Optional<Review> findByOrder_IdPesanan(Long orderId);

  boolean existsByOrder_IdPesanan(Long orderId);
}
