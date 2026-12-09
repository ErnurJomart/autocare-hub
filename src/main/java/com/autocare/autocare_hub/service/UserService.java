package com.autocare.autocare_hub.service;

import com.autocare.autocare_hub.dto.RegisterRequest;
import com.autocare.autocare_hub.model.User;

public interface UserService {
    User register(RegisterRequest request);
    User findByEmail(String email);
}