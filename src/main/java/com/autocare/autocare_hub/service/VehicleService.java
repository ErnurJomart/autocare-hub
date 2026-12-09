package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.dto.VehicleRequest;
import com.autocare.autocare_hub.model.Vehicle;

import java.util.List;

public interface VehicleService {
    List<Vehicle> getUserVehicles(String userEmail);
    Vehicle addVehicle(String userEmail, VehicleRequest request);
    void deleteVehicle(String userEmail, Long vehicleId);
}