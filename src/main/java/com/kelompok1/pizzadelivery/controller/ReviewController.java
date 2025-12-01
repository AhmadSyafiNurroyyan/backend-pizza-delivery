package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.ReviewRequest;
import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

  private final ReviewService reviewService;

  @PatchMapping("/{idPesanan}/review")
  public ResponseEntity<ApiResponseV2<Void>> submitReview(
      @PathVariable Long idPesanan,
      @Valid @RequestBody ReviewRequest request,
      Authentication authentication) {
    try {
      String email = authentication.getName();
      reviewService.submitReview(idPesanan, request, email);
      return ResponseEntity.ok(ApiResponseV2.sukses("Ulasan berhasil dikirim", null));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mengirim ulasan: " + e.getMessage()));
    }
  }
}
