package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.*;
import com.kelompok1.pizzadelivery.dto.response.LoginResponse;
import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.enums.UserRole;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import com.kelompok1.pizzadelivery.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;
  private final AuthenticationManager authenticationManager;

  @Transactional
  public String login(LoginRequestV2 request) {
    // Authenticate user
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

    // Generate JWT token
    return jwtTokenProvider.generateToken(authentication);
  }

  public LoginResponse getUserInfo(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    return LoginResponse.builder()
        .idAkun(user.getIdAkun())
        .nama(user.getNama())
        .email(user.getEmail())
        .noHp(user.getNoHp())
        .dob(user.getDob())
        .role(user.getRole().name())
        .build();
  }

  @Transactional
  public void register(RegisterRequestV2 request) {
    // Check if email already exists
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new RuntimeException("Email sudah terdaftar");
    }

    // Create new user
    User user = new User();
    user.setNama(request.getNama());
    user.setEmail(request.getEmail());
    user.setPassword(request.getPassword()); // Plain text - no encoding
    user.setNoHp(request.getNoHp());
    user.setRole(UserRole.valueOf(request.getRole().toUpperCase()));
    user.setCreatedAt(LocalDateTime.now());

    userRepository.save(user);
  }

  @Transactional
  public void forgotPassword(ForgotPasswordRequest request) {
    User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new RuntimeException("Email tidak ditemukan"));

    // Generate reset token
    String resetToken = UUID.randomUUID().toString();
    user.setResetToken(resetToken);
    user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Token valid for 1 hour

    userRepository.save(user);

    // In production, send email with reset link
    // For now, just log or return token
    System.out.println("Reset token for " + user.getEmail() + ": " + resetToken);
  }

  @Transactional
  public void resetPassword(ResetPasswordRequest request) {
    User user = userRepository.findByResetToken(request.getToken())
        .orElseThrow(() -> new RuntimeException("Token tidak valid"));

    // Check if token is expired
    if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
      throw new RuntimeException("Token sudah kadaluarsa");
    }

    // Update password
    user.setPassword(request.getPasswordBaru()); // Plain text - no encoding
    user.setResetToken(null);
    user.setResetTokenExpiry(null);

    userRepository.save(user);
  }

  // LOGIN DENGAN USERNAME (untuk Staff UI)
  @Transactional
  public String loginWithUsername(LoginRequestV2 request) {
    // Field 'email' di request sebenarnya isinya 'username' (dari staff frontend)
    String usernameOrEmail = request.getEmail();

    // Coba cari by username dulu, kalau ga ada cari by email
    User user = userRepository.findByUsername(usernameOrEmail)
        .or(() -> userRepository.findByEmail(usernameOrEmail))
        .orElseThrow(() -> new RuntimeException("Username/Email tidak ditemukan"));

    // Authenticate menggunakan username atau email
    String identifier = user.getUsername() != null ? user.getUsername() : user.getEmail();
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(identifier, request.getPassword()));

    return jwtTokenProvider.generateToken(authentication);
  }

  public LoginResponse getUserInfoByUsername(String usernameOrEmail) {
    // Coba cari by username dulu, kalau ga ada cari by email
    User user = userRepository.findByUsername(usernameOrEmail)
        .or(() -> userRepository.findByEmail(usernameOrEmail))
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    return LoginResponse.builder()
        .idAkun(user.getIdAkun())
        .nama(user.getNama())
        .email(user.getEmail())
        .username(user.getUsername())
        .noHp(user.getNoHp())
        .dob(user.getDob())
        .role(user.getRole().name())
        .outletId(user.getOutletId())
        .build();
  }

  // CHANGE PASSWORD (untuk user yang sudah login - langsung tanpa email)
  @Transactional
  public void changePassword(String email, ChangePasswordRequest request) {
    // Validasi password match
    if (!request.getPasswordBaru().equals(request.getKonfirmasiPassword())) {
      throw new RuntimeException("Password dan konfirmasi password tidak cocok");
    }

    // Find user by email
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    // Update password (plain text - no encoding)
    user.setPassword(request.getPasswordBaru());
    user.setUpdatedAt(LocalDateTime.now());

    userRepository.save(user);
  }
}
