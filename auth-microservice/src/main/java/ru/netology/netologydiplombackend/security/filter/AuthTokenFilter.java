package ru.netology.netologydiplombackend.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.netology.netologydiplombackend.entity.TokenEntity;
import ru.netology.netologydiplombackend.service.TokenService;
import ru.netology.netologydiplombackend.service.UserDetailsService;

import java.io.IOException;


@RequiredArgsConstructor
@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    private final TokenService service;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("auth-token");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            TokenEntity tokenEntity = service.findByToken(token);
            UserDetails user = userDetailsService.loadUserByUsername(tokenEntity.getUser().getLogin());
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null);
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
        }
        filterChain.doFilter(request, response);
    }
}
