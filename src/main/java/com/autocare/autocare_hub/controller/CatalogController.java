package com.autocare.autocare_hub.controller;

import com.autocare.autocare_hub.model.ServiceCategory;
import com.autocare.autocare_hub.service.ServiceItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final ServiceItemService serviceItemService;

    public CatalogController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String query,
                          @RequestParam(required = false) ServiceCategory category,
                          Model model) {
        model.addAttribute("services", serviceItemService.search(query, category));
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("query", query == null ? "" : query);
        return "catalog";
    }
}