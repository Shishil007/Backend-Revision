package com.telusko.springdatajpademo.controller;

import com.telusko.springdatajpademo.dto.CreateUserDtoRequest;
import com.telusko.springdatajpademo.dto.LoginRequestDto;
import com.telusko.springdatajpademo.dto.LoginResponseDto;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody CreateUserDtoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createNewUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto dto){
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.authenticateUser(dto));
    }
}
