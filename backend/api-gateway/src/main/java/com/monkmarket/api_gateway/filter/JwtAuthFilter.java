package com.monkmarket.api_gateway.filter;

import com.monkmarket.api_gateway.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProperties jwtProperties;

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(AUTH_HEADER);

        if(header == null || !header.startsWith(BEARER_PREFIX)){
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(BEARER_PREFIX.length());

        try{
            Claims claims = parseToken(token);
            request = mutate(request, claims);
        }catch(ExpiredJwtException e){
            sendError(response, HttpStatus.UNAUTHORIZED, "Token expired");
            return;
        }catch(JwtException e){
            sendError(response, HttpStatus.UNAUTHORIZED, "Invalid token");
            return;
        }


        chain.doFilter(request, response);
    }

    @SuppressWarnings("unchecked")
    private HttpServletRequest mutate(HttpServletRequest orignal, Claims claims) {
        String userId = claims.getSubject();
        String email = claims.get("email", String.class);

        List<String> roles = claims.get("roles", List.class);
        return new HeaderMutatingRequest(orignal)
                .withHeader("X-User-Id", userId)
                .withHeader("X-User-Email", email != null ? email : "")
                .withHeader("X-User-Roles", roles != null ? String.join(",", roles) : "");
    }

    private Claims parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .requireIssuer(jwtProperties.issuer())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) throws IOException{
            response.setStatus(status.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"status\":%d,\"message\":\"%s\"}".formatted(status.value(), message));
    }
}