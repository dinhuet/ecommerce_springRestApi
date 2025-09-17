package com.dinh.main.config;

import com.dinh.main.models.Role;
import com.dinh.main.models.User;
import com.dinh.main.repository.RoleRepository;
import com.dinh.main.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationConfig {
    PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository
            , RoleRepository roleRepository) {
        return args -> {
           if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {
               Role adminRole = roleRepository.findByName("ADMIN")
                       .orElseGet(() -> roleRepository.save(
                               Role.builder()
                                       .name("ADMIN")
                                       .description("Administrator role")
                                       .build()
                       ));

               // Tạo user admin mặc định
               User adminUser = User.builder()
                       .email("admin@gmail.com")   // dùng email thay cho username
                       .fullName("Admin")
                       .password(passwordEncoder.encode("123456")) // mã hoá mật khẩu
                       .role(adminRole)
                       .build();

               userRepository.save(adminUser);

               log.warn("admin user has been created with default password: admin, please change");
           }
        };
    }
}
