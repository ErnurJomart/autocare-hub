package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.exception.ResourceNotFoundException;
import com.autocare.autocare_hub.model.ServiceCategory;
import com.autocare.autocare_hub.model.ServiceItem;
import com.autocare.autocare_hub.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public ServiceItemServiceImpl(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    @Override
    public List<ServiceItem> search(String query, ServiceCategory category) {
        boolean hasQuery = query != null && !query.isBlank();
        String trimmed = hasQuery ? query.trim() : "";

        if (category != null && hasQuery) {
            return serviceItemRepository.findByCategoryAndTitleContainingIgnoreCase(category, trimmed);
        }
        if (category != null) {
            return serviceItemRepository.findByCategory(category);
        }
        if (hasQuery) {
            return serviceItemRepository.findByTitleContainingIgnoreCase(trimmed);
        }
        return serviceItemRepository.findAll();
    }

    @Override
    public ServiceItem findById(Long id) {
        return serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Услуга не найдена"));
    }
}