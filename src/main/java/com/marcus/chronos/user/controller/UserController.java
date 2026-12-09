package com.marcus.chronos.user.controller;

import com.marcus.chronos.user.dto.request.RegisterUserRequest;
import com.marcus.chronos.user.dto.response.UserResponse;
import com.marcus.chronos.user.service.RegisterProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final RegisterProfessorService registerProfessorService;

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerProfessor(@Valid @RequestBody RegisterUserRequest request) {
        return registerProfessorService.register(request);
    }
}
