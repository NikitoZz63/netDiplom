package ru.netology.netologydiplombackend.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import ru.netology.netologydiplombackend.dto.AuthRequest;
import ru.netology.netologydiplombackend.dto.AuthResponse;
import ru.netology.netologydiplombackend.entity.UserEntity;
import ru.netology.netologydiplombackend.repository.UserRepository;
import ru.netology.netologydiplombackend.service.AuthService;

@Slf4j
@RequiredArgsConstructor
@RestController
public class AuthController {

    private final AuthService service;

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        String token = service.login(authRequest);

        log.info("success login");
        return ResponseEntity.ok(new AuthResponse(token));
    }


    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("auth-token") String token) {
        service.logout(token);

        log.info("Success logout");
        return ResponseEntity.ok("Success logout");
    }


    @PostMapping("/reg")
    public UserEntity reg() {
        UserEntity user = new UserEntity();
        user.setLogin("admin");
        user.setPassword(passwordEncoder.encode("admin"));
        return repository.save(user);
    }


}
