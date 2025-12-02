package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.ReviewRequest;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.entity.Review;
import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import com.kelompok1.pizzadelivery.repository.ReviewRepository;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReviewService {

  private final ReviewRepository reviewRepository;
  private final OrderRepository orderRepository;
  private final UserRepository userRepository;

  @Transactional
  public void submitReview(Long orderId, ReviewRequest request, String userEmail) {
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    // Validate order belongs to user
    if (!order.getUser().getIdAkun().equals(user.getIdAkun())) {
      throw new RuntimeException("Pesanan bukan milik user ini");
    }

    // Validate order is completed
    if (order.getStatusPesanan() != OrderStatus.SELESAI) {
      throw new RuntimeException("Pesanan belum selesai");
    }

    // Check if already reviewed
    if (reviewRepository.existsByOrder_IdPesanan(orderId)) {
      throw new RuntimeException("Pesanan sudah diulas");
    }

    // Create review
    Review review = new Review();
    review.setOrder(order);
    review.setUser(user);
    review.setRating(request.getRating());
    review.setKomentar(request.getKomentar());
    review.setTanggalUlasan(LocalDateTime.now());

    reviewRepository.save(review);

    // Disable review option after submitted
    order.setOpsiUlasan(false);
    orderRepository.save(order);
  }
}
