package com.kelompok1.pizzadelivery.controller;

import com.kelompok1.pizzadelivery.dto.request.*;
import com.kelompok1.pizzadelivery.dto.response.ApiResponseV2;
import com.kelompok1.pizzadelivery.dto.response.LoginResponse;
import com.kelompok1.pizzadelivery.security.JwtTokenProvider;
import com.kelompok1.pizzadelivery.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthControllerV2 {

  private final AuthService authService;
  private final JwtTokenProvider jwtTokenProvider;

  @PostMapping("/login")
  public ResponseEntity<ApiResponseV2<LoginResponse>> login(@Valid @RequestBody LoginRequestV2 request) {
    try {
      String token = authService.login(request);
      LoginResponse userInfo = authService.getUserInfo(request.getEmail());
      return ResponseEntity.ok(ApiResponseV2.suksesWithToken("Login berhasil", userInfo, token));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Login gagal: " + e.getMessage()));
    }
  }

  // LOGIN UNTUK STAFF (menggunakan username, bukan email)
  @PostMapping("/auth/login")
  public ResponseEntity<ApiResponseV2<LoginResponse>> staffLogin(@Valid @RequestBody LoginRequestV2 request) {
    try {
      // UI Staff kirim 'username' di field email
      String token = authService.loginWithUsername(request);
      LoginResponse userInfo = authService.getUserInfoByUsername(request.getEmail()); // email field = username
      return ResponseEntity.ok(ApiResponseV2.suksesWithToken("Login berhasil", userInfo, token));
    } catch (Exception e) {
      return ResponseEntity.status(401)
          .body(ApiResponseV2.gagal("Login gagal: " + e.getMessage()));
    }
  }

  @PostMapping("/register")
  public ResponseEntity<ApiResponseV2<Void>> register(@Valid @RequestBody RegisterRequestV2 request) {
    try {
      authService.register(request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Registrasi berhasil", null));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Registrasi gagal: " + e.getMessage()));
    }
  }

  @PostMapping("/auth/lupa-pasword")
  public ResponseEntity<ApiResponseV2<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
    try {
      authService.forgotPassword(request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Link reset password telah dikirim ke email Anda", null));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Reset password gagal: " + e.getMessage()));
    }
  }

  @PostMapping("/auth/reset-pasword")
  public ResponseEntity<ApiResponseV2<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
    try {
      authService.resetPassword(request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Password berhasil direset", null));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Reset password gagal: " + e.getMessage()));
    }
  }

  // CHANGE PASSWORD - Langsung tanpa email (untuk user yang sudah login)
  @PostMapping("/auth/change-password")
  public ResponseEntity<ApiResponseV2<Void>> changePassword(
      @Valid @RequestBody ChangePasswordRequest request) {
    try {
      // Use email from request body
      authService.changePassword(request.getEmail(), request);
      return ResponseEntity.ok(ApiResponseV2.sukses("Password berhasil diubah", null));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(ApiResponseV2.gagal("Gagal mengubah password: " + e.getMessage()));
    }
  }
}
