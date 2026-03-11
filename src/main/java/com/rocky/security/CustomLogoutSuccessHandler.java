package com.rocky.security;

import com.rocky.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomLogoutSuccessHandler
        implements LogoutSuccessHandler {

    private final AuditService auditService;

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        if(authentication!=null){

            auditService.log(authentication.getName(),
                    "LOGOUT",
                    request.getRemoteAddr());
        }

        HttpSession session=request.getSession(false);

        if(session!=null)
            session.invalidate();

        response.sendRedirect("/logout-success");
    }
}
