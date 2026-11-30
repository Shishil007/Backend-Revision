package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateUserDtoRequest;
import com.telusko.springdatajpademo.dto.LoginRequestDto;
import com.telusko.springdatajpademo.dto.LoginResponseDto;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.enums.Role;
import com.telusko.springdatajpademo.exception.UserAlreadyExistsException;
import com.telusko.springdatajpademo.repositories.UserRepository;
import com.telusko.springdatajpademo.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserDto createNewUser(CreateUserDtoRequest dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User with given email already exists");
        }

        User u = new User();

        u.setName(dto.getName());
        u.setEmail(dto.getEmail());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setRole(Role.USER);

        return userService.toDto(userRepository.save(u));
    }

    public LoginResponseDto authenticateUser(LoginRequestDto dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );
        String jwtToken = jwtService.generateJwtToken(
                (UserDetails) Objects.requireNonNull(authentication.getPrincipal()));

        return new LoginResponseDto(jwtToken);
    }

}
