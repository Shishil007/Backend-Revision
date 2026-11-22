package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateUserDto;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.repositories.OrderRepository;
import com.telusko.springdatajpademo.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<UserDto> getAllUsersPaginated(int page, int pageSize, String direction, String sortBy) {
        Sort sort;
        sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, pageSize, sort);

        Page<User> usersPage = userRepository.findAll(pageable);

        List<UserDto> userDtoList = new ArrayList<>();
        usersPage.forEach(user -> userDtoList.add(new UserDto(user.getId(), user.getName(), user.getEmail())));
        return userDtoList;
    }

    public UserDto addNewUser(CreateUserDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        return toDto(userRepository.save(user));
    }

    public UserDto getUserById(Long id) {
        return toDto(findUserById(id));
    }

    public UserDto updateUserById(Long id, CreateUserDto dto) {
        User u = findUserById(id);

        u.setName(dto.getName());
        u.setEmail(dto.getEmail());

        return toDto(userRepository.save(u));
    }

    @Transactional
    public UserDto patchUserById(Long id, CreateUserDto dto) {
        User u = findUserById(id);
        // PATCH = partial update: only change fields the client actually sent
        if (dto.getName() != null && !dto.getName().isBlank()) {
            u.setName(dto.getName());
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            u.setEmail(dto.getEmail());
        }

        return toDto(u);
    }

    @Transactional
    public boolean deleteUserById(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        // orders.user_id references users.id, so remove the user's orders first
        orderRepository.deleteByUserId(id);
        userRepository.deleteById(id);
        return true;
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with given id not found"));
    }

    private UserDto toDto(User user) {

        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
