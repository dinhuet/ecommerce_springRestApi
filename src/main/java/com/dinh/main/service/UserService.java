package com.dinh.main.service;

import com.dinh.main.exception.AppException;
import com.dinh.main.exception.ErrorCode;
import com.dinh.main.mapper.UserMapper;
import com.dinh.main.models.Role;
import com.dinh.main.models.User;
import com.dinh.main.models.dto.request.RegisterDTO;
import com.dinh.main.models.dto.request.UserUpdateRequest;
import com.dinh.main.models.dto.response.UserResponse;
import com.dinh.main.repository.RoleRepository;
import com.dinh.main.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, UserMapper userMapper, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
    }

    public UserResponse save(User user) {

        user.setRole(roleRepository.findByName("USER").orElseThrow(()
        -> new AppException(ErrorCode.ROLE_NOTFOUND)));
        userRepository.save(user);

        return userMapper.UserToUserResponse(user);
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOTFOUND));

        user.setFullName(request.getFirstname() + " " + request.getLastname());
        user.setPassword(request.getPassword());
        user.setAddress(request.getAddress());
        user.setPhone(request.getPhone());

        return save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> findAll() {
        log.info("Find All Users");
        return userRepository.findAll()
                .stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .username(user.getEmail())
                        .fullName(user.getFullName())
                        .role(user.getRole().getName())
                        .build())
                .toList();
    }

    @PostAuthorize("returnObject.username == authentication.name")
    public UserResponse findById(Long id) {
        log.info("Find User by ID {}", id);

        return userMapper.UserToUserResponse(userRepository.findById(id).orElseThrow(()
                -> new AppException(ErrorCode.USER_NOTFOUND)));
    }

    public UserResponse getMyInfo() {
        SecurityContext context = SecurityContextHolder.getContext();
        var name = context.getAuthentication().getName();

        return userMapper.UserToUserResponse(userRepository.findByEmail(name).orElseThrow(()
        -> new AppException(ErrorCode.USER_NOTFOUND)));
    }


    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public UserResponse findByEmail(String email) {
        return userMapper.UserToUserResponse(userRepository.findByEmail(email).orElseThrow(()
                -> new AppException(ErrorCode.USER_NOTFOUND)));    }
}
