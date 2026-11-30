package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateUserDtoRequest;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.exception.UserNotFoundException;
import com.telusko.springdatajpademo.repositories.OrderRepository;
import com.telusko.springdatajpademo.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    //------------------User-Scoped---------------------------

    public UserDto getCurrentUser() {
        User u = getLoggedInUser();
        return toDto(u);
    }

    public UserDto updateCurrentUser(CreateUserDtoRequest dto) {
        User u = getLoggedInUser();
        return updateUserById(u.getId(), dto);
    }


    //----------------------Admin Scoped----------------------------

    public UserDto getUserById(Long id) {
        return toDto(findUserById(id));
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public UserDto updateUserById(Long id, CreateUserDtoRequest dto) {
        User u = findUserById(id);

        u.setName(dto.getName());
        u.setEmail(dto.getEmail());

        return toDto(userRepository.save(u));
    }

    @Transactional
    public UserDto patchUserById(Long id, CreateUserDtoRequest dto) {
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

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with given id not found"));
    }

    public UserDto toDto(User user) {

        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }

    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    public User getLoggedInUser() {
        String email = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication())
                .getName();
        return findUserByEmail(email);
    }
}
