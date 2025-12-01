package com.kelompok1.pizzadelivery.enums;

public enum OrderStatus {
  PENDING, // Menunggu pembayaran
  DIPROSES, // Sedang diproses staff
  SIAP_DIANTAR, // Siap untuk diantar (dari UI Staff)
  DIKIRIM, // Siap untuk dikirim
  DALAM_PERJALANAN, // Driver sedang mengirim
  SELESAI, // Pesanan selesai
  DIBATALKAN // Pesanan dibatalkan
}
