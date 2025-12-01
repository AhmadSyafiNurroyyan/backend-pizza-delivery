package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.MenuResponse;
import com.kelompok1.pizzadelivery.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MenuController {

  private final MenuService menuService;

  @GetMapping("/menu")
  public ResponseEntity<ApiResponseV2<List<MenuResponse>>> getAllMenu() {
    try {
      List<MenuResponse> menus = menuService.getAllMenu();
      return ResponseEntity.ok(ApiResponseV2.sukses("Berhasil mendapatkan data menu", menus));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mendapatkan data menu: " + e.getMessage()));
    }
  }
}
