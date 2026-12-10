package com.resolvedesk.notification.config;

import com.resolvedesk.notification.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        // Không có Bearer Token thì để SecurityConfig quyết định endpoint có bị chặn không.
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {
            UUID userId = jwtService.getUserId(token);
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();

            List<String> roles = jwtService.getRoles(token);
            if (roles != null) {
                for (String role : roles) {
                    // hasRole("AGENT") của Spring Security cần authority ROLE_AGENT.
                    authorities.add(
                            new SimpleGrantedAuthority("ROLE_" + role)
                    );
                }
            }

            List<String> permissions = jwtService.getPermissions(token);
            if (permissions != null) {
                for (String permission : permissions) {
                    // Permission giữ nguyên, ví dụ TICKET_ASSIGN.
                    authorities.add(
                            new SimpleGrantedAuthority(permission)
                    );
                }
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId.toString(),
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException exception) {
            // Token sai/hết hạn: không xác thực user này.
            // SecurityConfig sẽ trả 401 khi gọi API yêu cầu đăng nhập.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}