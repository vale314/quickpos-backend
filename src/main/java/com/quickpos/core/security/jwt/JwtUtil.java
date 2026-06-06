package com.quickpos.core.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final String secret;
    private final Long expiration;

    // 1. Inyecta los valores seguros que configuramos en tu application.yml
    public JwtUtil(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.expiration}") Long expiration) {
        this.secret = secret;
        this.expiration = expiration;
    }

    // 2. Convierte tu texto secreto en una llave criptográfica inquebrantable (HMAC-SHA)
    private Key getSigningKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 3. Extrae el identificador del usuario (email o public_id) que viene dentro del token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 4. Extrae la fecha exacta en la que este token dejará de ser válido
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // 5. Herramienta genérica para sacar cualquier dato ("Claim") escondido en el token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 6. Usa tu llave secreta para "abrir" el token de forma segura y leer sus datos
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 7. Revisa si el reloj actual ya superó la fecha de expiración del token
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 8. Método principal que llamaremos cuando el usuario haga Login exitoso
    public String generateToken(String username) {
        // Aquí adentro (HashMap) podríamos guardar su ROL o su TIENDA en un futuro
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    // 9. Construye físicamente el token: le pone los datos, fechas y lo firma criptográficamente
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact(); // compact() lo convierte en el típico texto largo separado por puntos
    }

    // 10. Valida 2 cosas: Que el token le pertenezca a este usuario y que NO esté vencido
    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }
}