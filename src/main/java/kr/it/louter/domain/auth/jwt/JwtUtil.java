package kr.it.louter.domain.auth.jwt;

import kr.it.louter.domain.auth.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import io.jsonwebtoken.security.Keys;
import java.security.Key;

@RequiredArgsConstructor
public class JwtUtil {
    protected final Key key;
    protected final Long expiration;

    public JwtUtil(String secretKey, long expiration) {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
        this.expiration = expiration;
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            return Long.parseLong(authentication.getName());
        }
        return null;
    }

}
