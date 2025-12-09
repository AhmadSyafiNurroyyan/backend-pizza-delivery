package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.response.OutletResponse;
import com.kelompok1.pizzadelivery.entity.Outlet;
import com.kelompok1.pizzadelivery.repository.OutletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OutletService {

  private final OutletRepository outletRepository;

  public List<OutletResponse> getAllActiveOutlets() {
    List<Outlet> outlets = outletRepository.findByActiveTrue();

    return outlets.stream()
        .map(outlet -> OutletResponse.builder()
            .idOutlet(outlet.getIdOutlet())
            .outletCode(outlet.getOutletCode())
            .nama(outlet.getNama())
            .address(outlet.getAddress())
            .latitude(outlet.getLatitude())
            .longitude(outlet.getLongitude())
            .phone(outlet.getPhone())
            .operatingHours(outlet.getOperatingHours())
            .active(outlet.getActive())
            .build())
        .collect(Collectors.toList());
  }
}
