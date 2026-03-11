package com.rocky.security;

import com.rocky.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final AccessTokenService tokenService;
    private final AuditService auditService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        String token=tokenService.generateToken();

        HttpSession session=request.getSession();

        session.setAttribute("ACCESS_TOKEN",token);

        response.addHeader("X-AUTH-TOKEN",token);

        auditService.log(authentication.getName(),
                "LOGIN_SUCCESS",
                request.getRemoteAddr());

        boolean admin=authentication.getAuthorities()
                .stream()
                .anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"));

        if(admin)
            response.sendRedirect("/admin/dashboard");
        else
            response.sendRedirect("/home");
    }
}