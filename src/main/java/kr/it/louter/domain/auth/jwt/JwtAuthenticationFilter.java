package kr.it.louter.domain.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import kr.it.louter.domain.auth.exception.TokenExpiredException;

public class JwtAuthenticationFilter extends JwtUtil{
    public JwtAuthenticationFilter(String secretKey, long expiration) {
        super(secretKey, expiration);
    }

    public Long userIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return Long.parseLong(claims.getSubject());
    }

    public void validateToken(String token) {
        try{
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
        } catch (ExpiredJwtException e){
            throw new TokenExpiredException(e.getMessage());
        } catch (JwtException | IllegalArgumentException e){
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    public String roleFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("role", String.class);
    }
}
