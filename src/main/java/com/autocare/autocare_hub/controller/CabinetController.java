package com.autocare.autocare_hub.controller;

import com.autocare.autocare_hub.dto.VehicleRequest;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.model.Vehicle;
import com.autocare.autocare_hub.service.OrderService;
import com.autocare.autocare_hub.service.UserService;
import com.autocare.autocare_hub.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/cabinet")
public class CabinetController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final OrderService orderService;

    public CabinetController(UserService userService,
                             VehicleService vehicleService,
                             OrderService orderService) {
        this.userService = userService;
        this.vehicleService = vehicleService;
        this.orderService = orderService;
    }

    @GetMapping
    public String cabinet(Principal principal, Model model) {
        User user = userService.findByEmail(principal.getName());
        List<Vehicle> vehicles = vehicleService.getUserVehicles(principal.getName());

        model.addAttribute("user", user);
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("orders", orderService.getUserOrders(principal.getName()));
        if (!model.containsAttribute("vehicleRequest")) {
            model.addAttribute("vehicleRequest", new VehicleRequest());
        }
        return "cabinet";
    }

    @PostMapping("/vehicles")
    public String addVehicle(Principal principal,
                             @Valid @ModelAttribute("vehicleRequest") VehicleRequest request,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.findByEmail(principal.getName()));
            model.addAttribute("vehicles", vehicleService.getUserVehicles(principal.getName()));
            model.addAttribute("orders", orderService.getUserOrders(principal.getName()));
            return "cabinet";
        }

        vehicleService.addVehicle(principal.getName(), request);
        redirectAttributes.addFlashAttribute("successMessage", "Автомобиль добавлен в ваш гараж!");
        return "redirect:/cabinet";
    }

    @PostMapping("/vehicles/{id}/delete")
    public String deleteVehicle(Principal principal,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        vehicleService.deleteVehicle(principal.getName(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Автомобиль удалён из гаража.");
        return "redirect:/cabinet";
    }
}