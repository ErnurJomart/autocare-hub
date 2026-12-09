package com.autocare.autocare_hub.controller;

import com.autocare.autocare_hub.dto.RegisterRequest;
import com.autocare.autocare_hub.exception.InvalidRegistrationException;
import com.autocare.autocare_hub.exception.UserAlreadyExistsException;
import com.autocare.autocare_hub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.register(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Аккаунт создан! Теперь войдите со своим e-mail и паролем.");
            return "redirect:/login";
        } catch (UserAlreadyExistsException | InvalidRegistrationException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }
}