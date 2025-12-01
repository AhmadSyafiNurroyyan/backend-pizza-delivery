package com.kelompok1.pizzadelivery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth") // Endpoint utama: /api/auth
@CrossOrigin(origins = "*")  // Izinkan akses dari HTML manapun
public class AuthController {

    // =================================================================
    // KONFIGURASI DATABASE AIVEN (Sesuai KoneksiTest.java)
    // =================================================================
    private final String DB_URL = "jdbc:mysql://mysql-2371d0ba-pizzadelivery.g.aivencloud.com:25048/pizza_delivery_db?sslMode=REQUIRED";
    private final String DB_USER = "avnadmin";
    private final String DB_PASS = "AVNS_52-FtcKa4JOQn7Z8ZD9";

    @PostMapping("/login") // Endpoint login: /api/auth/login
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String reqUsername = payload.get("username");
        String reqPassword = payload.get("password");

        // 1. Validasi Input
        if (reqUsername == null || reqPassword == null || reqUsername.isEmpty() || reqPassword.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username dan Password wajib diisi"));
        }

        // 2. Koneksi & Cek Database
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            
            // Query: Cari staff di tabel 'staff' dan gabungkan dengan info 'outlets'
            String sql = "SELECT s.id, s.full_name, s.username, o.name as outlet_name, o.outlet_code " +
                         "FROM staff s " +
                         "JOIN outlets o ON s.outlet_id = o.id " +
                         "WHERE s.username = ? AND s.password = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, reqUsername);
            stmt.setString(2, reqPassword);
            
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // LOGIN SUKSES: Ambil data dari database
                Map<String, Object> response = new HashMap<>();
                response.put("id", rs.getInt("id"));
                response.put("nama", rs.getString("full_name"));
                response.put("username", rs.getString("username"));
                response.put("role", "STAFF");
                response.put("outlet", rs.getString("outlet_name"));
                response.put("outletCode", rs.getString("outlet_code"));
                
                return ResponseEntity.ok(response);
            } else {
                // LOGIN GAGAL: User tidak ditemukan atau password salah
                return ResponseEntity.status(401).body(Map.of("message", "Username atau Password Salah"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("message", "Database Error: " + e.getMessage()));
        }
    }
}