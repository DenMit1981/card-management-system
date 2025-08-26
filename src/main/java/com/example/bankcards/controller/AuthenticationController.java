package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UserLoginRequestDto;
import com.example.bankcards.dto.request.UserRegisterRequestDto;
import com.example.bankcards.dto.response.UserLoginResponseDto;
import com.example.bankcards.dto.response.UserRegisterResponseDto;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication controller")
public class AuthenticationController {

    private final UserService userService;

    @PostMapping("/signup")
    @Operation(summary = "Registration a new user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserRegisterResponseDto registration(@RequestBody @Valid UserRegisterRequestDto userDto) {
        return userService.registration(userDto);
    }

    @PostMapping("/signin")
    @Operation(summary = "Authentication and generation JWT token")
    @ResponseStatus(HttpStatus.OK)
    public UserLoginResponseDto authentication(@RequestBody @Valid UserLoginRequestDto userDto) {
        return userService.authentication(userDto);
    }
}
