package com.telusko.springdatajpademo.controller;

import com.telusko.springdatajpademo.dto.CreateUserDtoRequest;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    // ------------------ Self-Scoped-------------------------------

    @GetMapping("/me")
    public UserDto getCurrentUser() {
        return service.getCurrentUser();
    }

    @PutMapping("/me")
    public UserDto updateCurrentUser(@Valid @RequestBody CreateUserDtoRequest dto) {
        return service.updateCurrentUser(dto);
    }

    //------------------------- Admin-Scoped------------------------

    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return service.getUserById(id);
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getAllUsers());
    }

    @PutMapping("/{id}")
    public UserDto updateUserById(@PathVariable Long id, @Valid @RequestBody CreateUserDtoRequest dto) {
        return service.updateUserById(id, dto);
    }

    @PatchMapping("/{id}")
    public UserDto patchUserById(@PathVariable Long id, @RequestBody CreateUserDtoRequest dto) {
        return service.patchUserById(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
        boolean deleted = service.deleteUserById(id);
        return deleted
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }


    @GetMapping("/paginated")
    public ResponseEntity<List<UserDto>> getAllUsersPaginated(@RequestParam int page, @RequestParam int pageSize,
                                                              @RequestParam(defaultValue = "asc") String direction,
                                                              @RequestParam(defaultValue = "name") String sortBy) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getAllUsersPaginated(page, pageSize, direction, sortBy));
    }
}
