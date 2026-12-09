package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.dto.RegisterRequest;
import com.autocare.autocare_hub.exception.InvalidRegistrationException;
import com.autocare.autocare_hub.exception.ResourceNotFoundException;
import com.autocare.autocare_hub.exception.UserAlreadyExistsException;
import com.autocare.autocare_hub.model.User;
import com.autocare.autocare_hub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private static final Set<String> WEAK_PASSWORDS = Set.of(
            "12345678", "123456789", "password1", "qwerty123", "11111111", "00000000"
    );

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String password = request.getPassword();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new UserAlreadyExistsException("Пользователь с таким e-mail уже зарегистрирован");
        }

        validatePassword(password, request.getConfirmPassword(), normalizedEmail);

        String hash = passwordEncoder.encode(password);
        User user = new User(request.getFullName().trim(), normalizedEmail, hash);
        return userRepository.save(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    private void validatePassword(String password, String confirmPassword, String email) {
        if (password == null || password.length() < 8) {
            throw new InvalidRegistrationException("Пароль должен содержать минимум 8 символов");
        }

        boolean hasLetter = password.matches(".*[A-Za-zА-Яа-я].*");
        boolean hasDigit = password.matches(".*\\d.*");
        if (!hasLetter || !hasDigit) {
            throw new InvalidRegistrationException("Пароль должен содержать и буквы, и цифры");
        }

        String lowerPassword = password.toLowerCase();
        String loginPart = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;

        if (WEAK_PASSWORDS.contains(lowerPassword)) {
            throw new InvalidRegistrationException("Слишком простой пароль. Придумайте более надёжный");
        }
        if (lowerPassword.equals(email) || lowerPassword.equals(loginPart)) {
            throw new InvalidRegistrationException("Пароль не может совпадать с e-mail или логином");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidRegistrationException("Пароль и подтверждение пароля не совпадают");
        }
    }
}