package com.dinh.main.controller.client;

import com.dinh.main.exception.AppException;
import com.dinh.main.exception.ErrorCode;
import com.dinh.main.models.User;
import com.dinh.main.models.dto.ApiResponse;
import com.dinh.main.models.dto.RegisterDTO;
import com.dinh.main.models.dto.UserUpdateRequest;
import com.dinh.main.service.RoleService;
import com.dinh.main.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@Valid @RequestBody RegisterDTO userDto) {
        ApiResponse<User> response = new ApiResponse<>();

        if (userService.existsByEmail(userDto.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);
        }

        User user = userService.registerDtoToUser(userDto);

        user.setRole(roleService.findRoleByName("USER"));
        userService.save(user);

        response.setResult(user);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<User>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> findById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable Long userId,
                                           @RequestBody UserUpdateRequest request) {
        User user = userService.findById(userId);

        user.setFullName(request.getFirstname() + " " + request.getLastname());
        user.setPassword(request.getPassword());
        user.setAddress(request.getAddress());
        user.setPhone(request.getPhone());

        userService.save(user);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{userId}")
    public void deleteUser(@PathVariable Long userId) {
        userService.deleteById(userId);
    }
}
