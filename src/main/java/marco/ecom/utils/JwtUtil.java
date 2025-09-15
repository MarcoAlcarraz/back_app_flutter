package marco.ecom.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import marco.ecom.models.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey  key = Keys.hmacShaKeyFor("ecd8eba3a9049d60a8d51466fbd5943fdddbdfede41ce78c67072b23923e481a".
            getBytes(StandardCharsets.UTF_8));

    private Claims getClaims(String token){
        return Jwts.parser()
                .verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public String extractUsername(String token){
        return getClaims(token).getSubject();
    }
    private boolean isTokenExpired(String token){
        return getClaims(token).getExpiration().before(new Date());
    }
    public boolean isTokenValid(String token, UserDetails userDetails){
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && ! isTokenExpired(token);
    }
    public  String generateToken(User user){
         long expirationMillis = 100 * 60 * 60 *24;//1 hora
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMillis);
        return Jwts.builder().subject(user.getEmail())
                .issuedAt(now).expiration(expiry).signWith(key).compact();
    }
}
