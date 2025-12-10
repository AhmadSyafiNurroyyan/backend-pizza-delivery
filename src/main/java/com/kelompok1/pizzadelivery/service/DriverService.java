package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.CompleteDeliveryRequest;
import com.kelompok1.pizzadelivery.dto.response.CompleteDeliveryResponse;
import com.kelompok1.pizzadelivery.dto.response.DeliveryTaskResponse;
import com.kelompok1.pizzadelivery.dto.response.PickupResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderListResponse;
import com.kelompok1.pizzadelivery.entity.Order;
import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.OrderRepository;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DriverService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;

  public List<DeliveryTaskResponse> getDeliveryTasks() {
    List<Order> orders = orderRepository.findByStatusPesanan(OrderStatus.DIKIRIM);

    return orders.stream()
        .map(order -> DeliveryTaskResponse.builder()
            .idPesanan(order.getIdPesanan())
            .statusPesanan(order.getStatusPesanan().name())
            .idOutlet(order.getOutlet().getIdOutlet())
            .alamatKirim(order.getAlamatKirim())
            .catatan(order.getCatatan())
            .metodeBayar(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : null)
            .build())
        .collect(Collectors.toList());
  }

  @Transactional
  public PickupResponse pickupOrder(Long orderId, String driverEmail) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    User driver = userRepository.findByEmail(driverEmail)
        .orElseThrow(() -> new RuntimeException("Driver tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DIKIRIM) {
      throw new RuntimeException("Pesanan tidak siap untuk diambil");
    }

    order.setDriver(driver);
    order.setStatusPesanan(OrderStatus.DALAM_PERJALANAN);
    Order savedOrder = orderRepository.save(order);

    return PickupResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idDriver(driver.getIdAkun())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .build();
  }

  @Transactional
  public CompleteDeliveryResponse completeDelivery(Long orderId, CompleteDeliveryRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DALAM_PERJALANAN) {
      throw new RuntimeException("Pesanan tidak dalam perjalanan");
    }

    order.setStatusPesanan(OrderStatus.SELESAI);
    order.setCatatanDriver(request.getCatatanDriver());
    order.setWaktuSelesai(LocalDateTime.now());
    order.setOpsiUlasan(true); // Enable review option
    Order savedOrder = orderRepository.save(order);

    return CompleteDeliveryResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .waktuSelesai(savedOrder.getWaktuSelesai())
        .build();
  }

  // ===== METHOD UNTUK UI FLUTTER DRIVER =====

  // GET AVAILABLE ORDERS (status DIKIRIM - setelah staff klik SERAHKAN DRIVER)
  @Transactional(readOnly = true)
  public List<OrderListResponse> getAvailableOrders(String outletId) {
    System.out.println("🔍 [DRIVER SERVICE] Fetching available orders, outletId filter: " + outletId);

    List<Order> allOrders = orderRepository.findAll();
    System.out.println("📊 [DRIVER SERVICE] Total orders in DB: " + allOrders.size());

    List<Order> orders = allOrders.stream()
        .filter(o -> {
          boolean isDikirim = o.getStatusPesanan() == OrderStatus.DIKIRIM;
          System.out.println("   Order #" + o.getIdPesanan() + " status: " + o.getStatusPesanan() + " -> DIKIRIM: "
              + isDikirim);
          return isDikirim;
        })
        .filter(o -> {
          if (outletId == null)
            return true;
          if (o.getOutlet() == null) {
            System.out.println("   ⚠️  Order #" + o.getIdPesanan() + " has NULL outlet!");
            return false;
          }
          boolean matches = o.getOutlet().getIdOutlet().toString().equals(outletId);
          System.out.println(
              "   Order #" + o.getIdPesanan() + " outlet: " + o.getOutlet().getIdOutlet() + " -> matches: " + matches);
          return matches;
        })
        .toList();

    System.out.println("✅ [DRIVER SERVICE] Filtered to " + orders.size() + " orders with status DIKIRIM");

    // Eagerly load lazy relationships to prevent LazyInitializationException
    orders.forEach(order -> {
      // Force Hibernate to initialize lazy-loaded entities
      if (order.getUser() != null) {
        order.getUser().getNama(); // 触发加载
      }
      if (order.getOrderItems() != null) {
        order.getOrderItems().forEach(item -> {
          if (item.getPizza() != null) {
            item.getPizza().getNamaMenu(); // 触发加载
          }
        });
      }
    });

    return orders.stream()
        .map(this::mapToOrderListResponse)
        .collect(Collectors.toList());
  }

  // GET ACTIVE DELIVERIES (status DALAM_PERJALANAN untuk driver tertentu)
  @Transactional(readOnly = true)
  public List<OrderListResponse> getActiveDeliveries(Long driverId) {
    System.out.println("🚚 [DRIVER SERVICE] Getting active deliveries for driver: " + driverId);

    List<Order> orders = orderRepository.findAll().stream()
        .filter(o -> o.getStatusPesanan() == OrderStatus.DALAM_PERJALANAN)
        .filter(o -> o.getDriver() != null && o.getDriver().getIdAkun().equals(driverId))
        .toList();

    System.out.println("📦 [DRIVER SERVICE] Found " + orders.size() + " active deliveries");

    // Eagerly load lazy relationships
    orders.forEach(order -> {
      if (order.getUser() != null) {
        order.getUser().getNama();
      }
      if (order.getOrderItems() != null) {
        order.getOrderItems().forEach(item -> {
          if (item.getPizza() != null) {
            item.getPizza().getNamaMenu();
          }
        });
      }
    });

    return orders.stream()
        .map(this::mapToOrderListResponse)
        .collect(Collectors.toList());
  }

  // GET DELIVERY HISTORY (status SELESAI untuk driver tertentu)
  @Transactional(readOnly = true)
  public List<OrderListResponse> getDeliveryHistory(Long driverId) {
    System.out.println("📜 [DRIVER SERVICE] Getting delivery history for driver: " + driverId);

    List<Order> orders = orderRepository.findAll().stream()
        .filter(o -> o.getStatusPesanan() == OrderStatus.SELESAI)
        .filter(o -> o.getDriver() != null && o.getDriver().getIdAkun().equals(driverId))
        .toList();

    System.out.println("📦 [DRIVER SERVICE] Found " + orders.size() + " completed deliveries");

    // Eagerly load lazy relationships
    orders.forEach(order -> {
      if (order.getUser() != null) {
        order.getUser().getNama();
      }
      if (order.getOrderItems() != null) {
        order.getOrderItems().forEach(item -> {
          if (item.getPizza() != null) {
            item.getPizza().getNamaMenu();
          }
        });
      }
    });

    return orders.stream()
        .map(this::mapToOrderListResponse)
        .collect(Collectors.toList());
  }

  // ACCEPT ORDER (assign driver + update status ke DALAM_PERJALANAN)
  @Transactional
  public OrderListResponse acceptOrder(Long orderId, Long driverId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    User driver = userRepository.findById(driverId)
        .orElseThrow(() -> new RuntimeException("Driver tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DIKIRIM) {
      throw new RuntimeException("Pesanan tidak tersedia untuk diambil");
    }

    order.setDriver(driver);
    order.setStatusPesanan(OrderStatus.DALAM_PERJALANAN);
    Order savedOrder = orderRepository.save(order);

    return mapToOrderListResponse(savedOrder);
  }

  // COMPLETE DELIVERY (update status ke SELESAI)
  @Transactional
  public OrderListResponse completeDeliveryDriver(Long orderId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.DALAM_PERJALANAN) {
      throw new RuntimeException("Pesanan tidak dalam perjalanan");
    }

    order.setStatusPesanan(OrderStatus.SELESAI);
    order.setWaktuSelesai(LocalDateTime.now());
    order.setOpsiUlasan(true);
    Order savedOrder = orderRepository.save(order);

    return mapToOrderListResponse(savedOrder);
  }

  // HELPER METHOD - Map Order ke OrderListResponse
  private OrderListResponse mapToOrderListResponse(Order order) {
    try {
      OrderListResponse response = new OrderListResponse();
      response.setId(order.getIdPesanan());
      response.setIdPesanan(order.getIdPesanan());

      // Null-safe customer name
      String customerName = "Unknown Customer";
      if (order.getUser() != null && order.getUser().getNama() != null) {
        customerName = order.getUser().getNama();
      }
      response.setCustomer(customerName);
      response.setCustomerName(customerName);
      response.setNamaPelanggan(customerName);

      response.setTotal(order.getTotalHarga());
      response.setTotalAmount(order.getTotalHarga());
      response.setTotalHarga(order.getTotalHarga());
      response.setStatus(order.getStatusPesanan().name());
      response.setStatusPesanan(order.getStatusPesanan().name());
      response.setPaymentMethod(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "CASH");
      response.setPaymentType(order.getMetodeBayar() != null ? order.getMetodeBayar().name() : "TUNAI");
      response.setAlamatKirim(order.getAlamatKirim());

      // Map order items with null safety
      List<OrderListResponse.OrderItemDTO> items = new ArrayList<>();
      if (order.getOrderItems() != null) {
        items = order.getOrderItems().stream()
            .map(item -> {
              try {
                OrderListResponse.OrderItemDTO dto = new OrderListResponse.OrderItemDTO();
                dto.setId(item.getId());

                // Null-safe pizza data
                if (item.getPizza() != null) {
                  dto.setMenuName(item.getPizza().getNamaMenu());
                  dto.setMenu_name(item.getPizza().getNamaMenu());
                  dto.setImageUrl(item.getPizza().getGambar());
                  dto.setImage_url(item.getPizza().getGambar());
                } else {
                  dto.setMenuName("Unknown Pizza");
                  dto.setMenu_name("Unknown Pizza");
                  dto.setImageUrl("https://images.unsplash.com/photo-1513104890138-7c749659a591?w=200");
                  dto.setImage_url("https://images.unsplash.com/photo-1513104890138-7c749659a591?w=200");
                }

                dto.setQuantity(item.getQuantity());
                dto.setSize(item.getSize() != null ? item.getSize().getName() : "Medium");
                dto.setCrustType(item.getCrust() != null ? item.getCrust().getName() : "Regular");
                dto.setCrust_type(item.getCrust() != null ? item.getCrust().getName() : "Regular");
                dto.setSpecialNotes(item.getSpecialInstructions());
                dto.setSpecial_notes(item.getSpecialInstructions());

                return dto;
              } catch (Exception e) {
                System.err.println("❌ Error mapping order item: " + e.getMessage());
                return null;
              }
            })
            .filter(dto -> dto != null)
            .toList();
      }

      response.setItems(items);
      return response;
    } catch (Exception e) {
      System.err.println("❌ [DRIVER SERVICE] Error mapping order #" + order.getIdPesanan() + ": " + e.getMessage());
      e.printStackTrace();
      throw new RuntimeException("Failed to map order: " + e.getMessage(), e);
    }
  }
}
