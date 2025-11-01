package ru.netology.netologydiplombackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.netology.netologydiplombackend.dto.AuthRequest;
import ru.netology.netologydiplombackend.dto.TokenDto;
import ru.netology.netologydiplombackend.entity.UserEntity;
import ru.netology.netologydiplombackend.repository.UserRepository;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserRepository repository;

    public String login(AuthRequest authRequest) {
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken
                .unauthenticated(authRequest.login(), authRequest.password());
        Authentication authenticationResponse = this.authenticationManager
                .authenticate(authenticationRequest);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authenticationResponse);
        SecurityContextHolder.setContext(context);
        String token = tokenService.tokenGeneration();
        Optional<UserEntity> user = repository.findByLogin(authRequest.login());
        TokenDto tokenDto = new TokenDto(user.get().getId(), token);

        return tokenService.saveToken(tokenDto);
    }

    public void logout(String token) {
        tokenService.delToken(token);
    }

}
