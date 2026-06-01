package com.vti.auth;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	// ⚙️ Tuỳ biến: các thông số này thường đặt trong application.yml
	@Value("${jwt.secret}")
	private String jwtSecret;
	@Value("${jwt.expiration-ms}")
	private long jwtExpirationMs;

	// 🧱 Cấu hình cố định: hàm sinh khóa ký
	private Key getSigningKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	// ⚙️ Sinh token kèm role
	public String generateToken(UserDetails user) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", user.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toList()));

		return Jwts.builder().setClaims(claims).setSubject(user.getUsername()).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
				.signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();
	}

	public String extractUsername(String token) {
		return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody().getSubject();
	}

	public boolean validateToken(String token, UserDetails user) {
		try {
			String username = extractUsername(token);
			return username.equals(user.getUsername()) && !isExpired(token);
		} catch (JwtException e) {
			return false;
		}
	}

	private boolean isExpired(String token) {
		Date exp = Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody()
				.getExpiration();
		return exp.before(new Date());
	}
}
