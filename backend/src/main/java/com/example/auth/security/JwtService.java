package com.example.auth.security;
import java.util.*; import javax.crypto.SecretKey;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
@Service
public class JwtService {
 private final SecretKey key; private final long expirationMs;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expirationMs) { this.key=Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)); this.expirationMs=expirationMs; }
 public String generate(String username,String role) { Date now=new Date(); return Jwts.builder().subject(username).claim("role",role).issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact(); }
 public Claims parse(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
 public long expirationSeconds(){return expirationMs/1000;}
}
