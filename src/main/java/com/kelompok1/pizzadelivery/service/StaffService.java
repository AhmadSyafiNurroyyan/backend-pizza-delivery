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
  @Transactional(readOnly = true)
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

          // Use denormalized customerName if available, fallback to user.getNama()
          String customerName = order.getCustomerName();
          if (customerName == null || customerName.isEmpty()) {
            customerName = order.getUser() != null ? order.getUser().getNama() : "Unknown";
          }

          response.setCustomer(customerName);
          response.setCustomerName(customerName);
          response.setNamaPelanggan(customerName);
          response.setTotal(order.getTotalHarga());
          response.setTotalAmount(order.getTotalHarga());
          response.setTotalHarga(order.getTotalHarga());
          response.setStatus(order.getStatusPesanan().name());
          response.setPaymentMethod(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "CASH");
          response.setPaymentType(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "TUNAI");

          // Map order items - use denormalized fields if available
          List<OrderListResponse.OrderItemDTO> items = order.getOrderItems().stream()
              .map(item -> {
                OrderListResponse.OrderItemDTO dto = new OrderListResponse.OrderItemDTO();
                dto.setId(item.getIdOrderItem());

                // Use denormalized fields if available
                String menuName = item.getMenuName();
                if (menuName == null || menuName.isEmpty()) {
                  menuName = item.getPizza() != null ? item.getPizza().getNamaMenu() : "Pizza";
                }
                dto.setMenuName(menuName);
                dto.setMenu_name(menuName);

                dto.setQuantity(item.getQuantity());

                String sizeName = item.getSizeName();
                if (sizeName == null || sizeName.isEmpty()) {
                  sizeName = item.getSize() != null ? item.getSize().getName() : "Medium";
                }
                dto.setSize(sizeName);

                String crustName = item.getCrustName();
                if (crustName == null || crustName.isEmpty()) {
                  crustName = item.getCrust() != null ? item.getCrust().getName() : "Regular";
                }
                dto.setCrustType(crustName);
                dto.setCrust_type(crustName);

                dto.setSpecialNotes(item.getSpecialInstructions());
                dto.setSpecial_notes(item.getSpecialInstructions());

                String imageUrl = item.getImageUrl();
                if (imageUrl == null || imageUrl.isEmpty()) {
                  imageUrl = item.getPizza() != null ? item.getPizza().getGambar() : null;
                }
                dto.setImageUrl(imageUrl);
                dto.setImage_url(imageUrl);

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
