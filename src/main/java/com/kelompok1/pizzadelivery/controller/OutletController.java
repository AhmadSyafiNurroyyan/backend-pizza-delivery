package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.OutletResponse;
import com.kelompok1.pizzadelivery.service.OutletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OutletController {

  private final OutletService outletService;

  @GetMapping("/outlets")
  public ResponseEntity<ApiResponseV2<List<OutletResponse>>> getAllOutlets() {
    try {
      List<OutletResponse> outlets = outletService.getAllActiveOutlets();
      return ResponseEntity.ok(ApiResponseV2.sukses("Berhasil mengambil data outlet", outlets));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mengambil data outlet: " + e.getMessage()));
    }
  }
}
