package ru.netology.netologydiplombackend.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;
import ru.netology.netologydiplombackend.dto.TokenDto;
import ru.netology.netologydiplombackend.entity.TokenEntity;
import ru.netology.netologydiplombackend.entity.UserEntity;
import ru.netology.netologydiplombackend.repository.TokenRepository;
import ru.netology.netologydiplombackend.repository.UserRepository;

import java.util.Optional;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {

    protected String token = "dsfsdfsdf";
    protected Long userId = 123123L;
    @InjectMocks
    private TokenService tokenService;
    @Mock
    private TokenRepository tokenRepository;
    @Mock
    private UserRepository userRepository;

    private UserEntity createUserEntity(Long userId) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setLogin("login");
        userEntity.setPassword("adasd");

        return userEntity;
    }

    private TokenEntity createTokenEntity(UserEntity userEntity, String token) {
        TokenEntity tokenEntity = new TokenEntity();
        tokenEntity.setToken(token);
        tokenEntity.setUser(userEntity);

        return tokenEntity;
    }

    @Test
    public void findByTokenNotFound() {
        Mockito.when(tokenRepository.findByToken(token))
                .thenReturn(Optional.empty());
        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                () -> tokenService.findByToken(token));
        Assertions.assertEquals("401 UNAUTHORIZED \"Token not found\"", ex.getMessage());
    }

    @Test
    public void getUserIDReturnUserId() {
        Mockito.when(tokenRepository.findByToken(token))
                .thenReturn(Optional.of(createTokenEntity
                        (createUserEntity(12313L), token)));

        Long actual = tokenService.getUserID(token);
        Long expected = 12313L;
        Assertions.assertEquals(expected, actual);
    }


    @Test
    public void getUserIDTokenNotFound() {
        Mockito.when(tokenRepository.findByToken(token))
                .thenReturn(Optional.empty());
        BadCredentialsException ex = Assertions.assertThrows(BadCredentialsException.class,
                () -> tokenService.getUserID(token));
        Assertions.assertEquals("token " + token + " not found", ex.getMessage());
    }

    @Test
    public void saveTokenReturnToken() {
        UserEntity user = createUserEntity(userId);
        TokenEntity tokenEntity = createTokenEntity(user, token);
        Mockito.when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));
        Mockito.when(tokenRepository.save(Mockito.any(TokenEntity.class)))
                .thenReturn(tokenEntity);
        String actual = tokenService.saveToken(new TokenDto(userId, token));
        String expected = "dsfsdfsdf";
        Assertions.assertEquals(expected, actual);

    }

    @Test
    public void delTokenTestBadCredentialsException() {
        Mockito.when(tokenRepository.findByToken(token))
                .thenReturn(Optional.empty());
        BadCredentialsException ex = Assertions.assertThrows(BadCredentialsException.class,
                () -> tokenService.getUserID(token));
        Assertions.assertEquals("token " + token + " not found", ex.getMessage());
    }

    @Test
    public void delTokenTestSubstring() {
        Mockito.when(tokenRepository.findByToken(token))
                .thenReturn(Optional.of(createTokenEntity(createUserEntity(123123L), token)));
        tokenService.delToken("Bearer " + token);
        verify(tokenRepository, times(1))
                .deleteByToken(token);
    }

}
