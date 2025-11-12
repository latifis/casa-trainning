package com.example.casatrainning.usecase;

import com.example.casatrainning.domain.User;
import com.example.casatrainning.presentation.rest.dto.*;
import com.example.casatrainning.repository.pgsql.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public GetUserResponse searchUser(String name) {
        Optional<User> userOptional = userRepository.findByName(name);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        User user = userOptional.get();
        GetUserResponse response = new GetUserResponse();
        response.setUserId(user.getUserId().toString());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }

}
