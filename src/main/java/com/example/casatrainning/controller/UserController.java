package com.example.casatrainning.controller;

import com.example.casatrainning.presentation.rest.dto.*;
import com.example.casatrainning.usecase.UserService;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/search")
    public ResponseEntity<GetUserResponse> getUser(@Param(value = "name") String name) {
        GetUserResponse response = userService.searchUser(name);
        return ResponseEntity.ok(response);
    }

}
