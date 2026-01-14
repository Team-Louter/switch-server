package kr.it.louter.domain.auth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtAuthenticationFilter jwtAuth;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (request.getMethod().equals("OPTIONS")) {
            filterChain.doFilter(request, response);
            return;
        }

//        String path = request.getRequestURI();

//        if (path.equals("/favicon.ico") ||
//                path.startsWith("/.well-known/") ||
//                path.equals("/") ||
//                (path.startsWith("/auth/") && !path.equals("/auth/signup/extra")) ||
//                path.startsWith("/oauth2") ||
//                path.startsWith("/login/oauth2") ||
//                path.startsWith("/oauth-test") ||
//                path.startsWith("/extra-signup") ||
//                path.startsWith("/email/") ||
//                path.startsWith("/swagger-ui/") ||
//                path.startsWith("/v3/api-docs") ||
//                path.startsWith("/api-docs")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
        String authHeader = request.getHeader("Authorization");
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7).trim();
        }

        if (token == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("token".equals(cookie.getName())) {
                        token = cookie.getValue();
                        break;
                    }
                }
            }
        }
//        if (token != null) {
//            try{
//                jwtAuth.validateToken(token);
//                Long userId = jwtAuth.userIdFromToken(token);
//                String role = jwtTokenProvider.getRole(token);
//                Authentication authentication = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
//                SecurityContextHolder.getContext().setAuthentication(authentication);
//            } catch(Exception e){
//                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                response.setContentType("application/json;charset=UTF-8");
//                response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Invalid JWT token\"}");
//                return;
//            }
//        }
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            jwtAuth.validateToken(token);
            Long userId = jwtAuth.userIdFromToken(token);
            String role = jwtTokenProvider.getRole(token);

            GrantedAuthority authority =
                    new SimpleGrantedAuthority("ROLE_" + role);

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of(authority)
                    );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }
}
