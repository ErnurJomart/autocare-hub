package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.dto.VehicleRequest;
import com.autocare.autocare_hub.exception.ResourceNotFoundException;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.model.Vehicle;
import com.autocare.autocare_hub.repository.UserRepository;
import com.autocare.autocare_hub.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Vehicle> getUserVehicles(String userEmail) {
        User user = getOwner(userEmail);
        return vehicleRepository.findByOwnerIdOrderByIdDesc(user.getId());
    }

    @Override
    public Vehicle addVehicle(String userEmail, VehicleRequest request) {
        User user = getOwner(userEmail);
        Vehicle vehicle = new Vehicle(
                request.getBrand().trim(),
                request.getModel().trim(),
                request.getManufactureYear(),
                request.getPlateNumber().trim().toUpperCase(),
                user
        );
        return vehicleRepository.save(vehicle);
    }

    @Override
    public void deleteVehicle(String userEmail, Long vehicleId) {
        User user = getOwner(userEmail);
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .filter(v -> v.getOwner().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден в вашем гараже"));
        vehicleRepository.delete(vehicle);
    }

    private User getOwner(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}