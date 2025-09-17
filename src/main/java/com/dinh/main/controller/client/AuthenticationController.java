package com.dinh.main.controller.client;

import com.dinh.main.models.User;
import com.dinh.main.models.dto.request.ApiResponse;
import com.dinh.main.models.dto.request.AuthenticationRequest;
import com.dinh.main.models.dto.request.IntrospectRequest;
import com.dinh.main.models.dto.response.AuthenticationResponse;
import com.dinh.main.models.dto.response.IntrospectResponse;
import com.dinh.main.service.AuthService;
import com.nimbusds.jose.JOSEException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthService authService;

    public AuthenticationController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    public ApiResponse<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) throws Exception {
        var result = authService.authenticate(request);

        return ApiResponse.<AuthenticationResponse>builder()
                .code(200)
                .result(result)
                .build();
    }

    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> login(@RequestBody IntrospectRequest request) throws ParseException, JOSEException {
        var result = authService.introspect(request);

        return ApiResponse.<IntrospectResponse>builder()
                .code(200)
                .result(result)
                .build();
    }
}
