package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.UpdateStatusRequest;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderStatusResponse;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

  private final OrderRepository orderRepository;

  public List<OrderListResponse> listPendingOrders() {
    List<Order> orders = orderRepository.findByStatusPesananOrderByTanggalPesanAsc(OrderStatus.PENDING);

    return orders.stream()
        .map(order -> OrderListResponse.builder()
            .idPesanan(order.getIdPesanan())
            .idAkun(order.getUser().getIdAkun())
            .tanggalPesan(order.getTanggalPesan())
            .alamatKirim(order.getAlamatKirim())
            .totalHarga(order.getTotalHarga())
            .statusPesanan(order.getStatusPesanan().name())
            .catatan(order.getCatatan())
            .build())
        .collect(Collectors.toList());
  }

  @Transactional
  public OrderStatusResponse updateOrderStatus(Long orderId, UpdateStatusRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    OrderStatus newStatus = OrderStatus.valueOf(request.getStatusPesanan());

    // Validate status transitions
    if (order.getStatusPesanan() == OrderStatus.PENDING && newStatus == OrderStatus.DIPROSES) {
      order.setStatusPesanan(newStatus);
    } else if (order.getStatusPesanan() == OrderStatus.DIPROSES && newStatus == OrderStatus.DIKIRIM) {
      order.setStatusPesanan(newStatus);
    } else {
      throw new RuntimeException("Transisi status tidak valid");
    }

    Order savedOrder = orderRepository.save(order);

    return OrderStatusResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .totalHarga(savedOrder.getTotalHarga())
        .build();
  }

  // METHOD UNTUK UI STAFF - Get Active Orders dengan Items Detail
  public List<OrderListResponse> getActiveOrdersWithItems(Long outletId) {
    // Ambil semua order yang belum selesai untuk outlet tertentu
    List<Order> orders = orderRepository.findAll().stream()
        .filter(o -> (outletId == null || o.getOutlet().getIdOutlet().equals(outletId))
            && o.getStatusPesanan() != OrderStatus.SELESAI
            && o.getStatusPesanan() != OrderStatus.DIBATALKAN)
        .toList();

    return orders.stream()
        .map(order -> {
          OrderListResponse response = new OrderListResponse();
          response.setId(order.getIdPesanan());
          response.setIdPesanan(order.getIdPesanan());
          response.setCustomer(order.getUser().getNama());
          response.setCustomerName(order.getUser().getNama());
          response.setNamaPelanggan(order.getUser().getNama());
          response.setTotal(order.getTotalHarga());
          response.setTotalAmount(order.getTotalHarga());
          response.setTotalHarga(order.getTotalHarga());
          response.setStatus(order.getStatusPesanan().name());
          response.setPaymentMethod(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "CASH");
          response.setPaymentType(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "TUNAI");

          // Map order items
          List<OrderListResponse.OrderItemDTO> items = order.getOrderItems().stream()
              .map(item -> {
                OrderListResponse.OrderItemDTO dto = new OrderListResponse.OrderItemDTO();
                dto.setId(item.getId());
                dto.setMenuName(item.getPizza().getNamaMenu());
                dto.setMenu_name(item.getPizza().getNamaMenu());
                dto.setQuantity(item.getQuantity());
                dto.setSize(item.getSize() != null ? item.getSize().getName() : "Medium");
                dto.setCrustType(item.getCrust() != null ? item.getCrust().getName() : "Regular");
                dto.setCrust_type(item.getCrust() != null ? item.getCrust().getName() : "Regular");
                dto.setSpecialNotes(item.getSpecialInstructions());
                dto.setSpecial_notes(item.getSpecialInstructions());
                dto.setImageUrl(item.getPizza().getGambar());
                dto.setImage_url(item.getPizza().getGambar());
                return dto;
              })
              .toList();

          response.setItems(items);
          return response;
        })
        .collect(Collectors.toList());
  }

  // METHOD UNTUK UPDATE STATUS DENGAN STRING (dari query param)
  @Transactional
  public OrderStatusResponse updateOrderStatusByString(Long orderId, String statusString) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    OrderStatus newStatus = OrderStatus.valueOf(statusString.toUpperCase());
    order.setStatusPesanan(newStatus);

    if (newStatus == OrderStatus.SELESAI) {
      order.setWaktuSelesai(LocalDateTime.now());
    }

    Order savedOrder = orderRepository.save(order);

    return OrderStatusResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .totalHarga(savedOrder.getTotalHarga())
        .build();
  }
}
