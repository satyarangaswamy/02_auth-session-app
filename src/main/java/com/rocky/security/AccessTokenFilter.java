package com.rocky.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AccessTokenFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String uri=request.getRequestURI();

        if(uri.equals("/login")
                || uri.equals("/logout")
                || uri.equals("/logout-success")
                || uri.equals("/access-denied")
                || uri.startsWith("/css")
                || uri.startsWith("/js")
                || uri.startsWith("/images")){
            filterChain.doFilter(request,response);
            return;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session=request.getSession(false);

        if(session!=null){

            String sessionToken=
                    (String)session.getAttribute("ACCESS_TOKEN");

            String requestToken=
                    request.getHeader("X-AUTH-TOKEN");

            if(sessionToken!=null && sessionToken.equals(requestToken)){

                filterChain.doFilter(request,response);
                return;
            }
        }

        response.sendRedirect("/login");
    }
}
