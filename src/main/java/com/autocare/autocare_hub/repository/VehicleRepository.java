package com.autocare.autocare_hub.repository;

import com.autocare.autocare_hub.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByOwnerIdOrderByIdDesc(Long ownerId);
}