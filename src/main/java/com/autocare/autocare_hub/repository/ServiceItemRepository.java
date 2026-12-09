package com.autocare.autocare_hub.repository;

import com.autocare.autocare_hub.model.ServiceCategory;
import com.autocare.autocare_hub.model.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByTitleContainingIgnoreCase(String query);
    List<ServiceItem> findByCategory(ServiceCategory category);
    List<ServiceItem> findByCategoryAndTitleContainingIgnoreCase(ServiceCategory category, String query);
}