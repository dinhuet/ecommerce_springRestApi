package com.dinh.main.service;

import com.dinh.main.exception.AppException;
import com.dinh.main.exception.ErrorCode;
import com.dinh.main.models.User;
import com.dinh.main.models.dto.request.AuthenticationRequest;
import com.dinh.main.models.dto.request.IntrospectRequest;
import com.dinh.main.models.dto.response.AuthenticationResponse;
import com.dinh.main.models.dto.response.IntrospectResponse;
import com.dinh.main.models.dto.response.UserResponse;
import com.dinh.main.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;

@Slf4j
@Service
public class AuthService {
    private final UserRepository userRepository;

    @NonFinal
    @Value("${jwt.signerKey}")
    String SIGNER_KEY;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) {
       User user = userRepository.findByEmail(authenticationRequest.getUsername())
               .orElseThrow(()-> new AppException(ErrorCode.USER_NOTFOUND));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        boolean authenticate = passwordEncoder.matches(authenticationRequest.getPassword()
                , user.getPassword());
        if (!authenticate) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        var token = generateToken(user);

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    private String buildScope(User user) {
        StringJoiner scope = new StringJoiner(" ");
        if (user.getRole() != null) {
            scope.add(user.getRole().getName());
        }

        return scope.toString();
    }

    public String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getEmail())
                .issuer("auth-service")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli()))
                .claim("scope", buildScope(user))
                .build();

        Payload payload = new Payload(claimsSet.toJSONObject());


        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException {
        var token = request.getToken();

        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

         SignedJWT signedJWT = SignedJWT.parse(token);

         Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();

         var verifiedJWT = signedJWT.verify(verifier);

         return IntrospectResponse.builder()
                 .valid(verifiedJWT && expirationTime.after(new Date()))
                 .build();
    }
}
