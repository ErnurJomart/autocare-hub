package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.model.ServiceCategory;
import com.autocare.autocare_hub.model.ServiceItem;

import java.util.List;

public interface ServiceItemService {
    List<ServiceItem> search(String query, ServiceCategory category);
    ServiceItem findById(Long id);
}