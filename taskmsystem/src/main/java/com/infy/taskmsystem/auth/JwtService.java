package com.infy.taskmsystem.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

import com.infy.taskmsystem.user.User;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationMs;

	public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {

		// Base64 secret (recommended)
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret.trim()));
		this.expirationMs = expirationMs;
	}

	/*
	 * --------------------------------------------------------- Legacy:
	 * subject-only token (kept for compatibility)
	 * ---------------------------------------------------------
	 */
	public String generateToken(String subject) {
		long now = System.currentTimeMillis();
		return Jwts.builder().subject(subject).issuedAt(new Date(now)).expiration(new Date(now + expirationMs))
				.signWith(key).compact();
	}

	/*
	 * --------------------------------------------------------- JWT with RBAC
	 * claims + jti (REQUIRED)
	 * ---------------------------------------------------------
	 */
	public String generateTokenForUser(User user) {
		long now = System.currentTimeMillis();
		String jti = UUID.randomUUID().toString();

		return Jwts.builder().subject(user.getEmail()) // principal
				.id(jti) // ✅ JWT ID
				.issuedAt(new Date(now)).expiration(new Date(now + expirationMs)).claim("userId", user.getId())
				.claim("fullName", user.getFullName()).claim("role", user.getRole().name()).signWith(key).compact();
	}

	/*
	 * --------------------------------------------------------- Variant with extra
	 * claims ---------------------------------------------------------
	 */
	public String generateTokenForUser(User user, Map<String, Object> extraClaims) {
		long now = System.currentTimeMillis();
		String jti = UUID.randomUUID().toString();

		var builder = Jwts.builder().subject(user.getEmail()).id(jti).issuedAt(new Date(now))
				.expiration(new Date(now + expirationMs)).claim("userId", user.getId())
				.claim("fullName", user.getFullName()).claim("role", user.getRole().name());

		if (extraClaims != null) {
			for (Map.Entry<String, Object> e : extraClaims.entrySet()) {
				String k = e.getKey();
				if (!"userId".equals(k) && !"fullName".equals(k) && !"role".equals(k)) {
					builder.claim(k, e.getValue());
				}
			}
		}

		return builder.signWith(key).compact();
	}

	/*
	 * --------------------------------------------------------- Extract helpers
	 * ---------------------------------------------------------
	 */

	public String extractSubject(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
	}

	public String extractJti(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getId();
	}

	public Long extractUserId(String token) {
		Object v = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("userId");

		return (v instanceof Number) ? ((Number) v).longValue() : null;
	}

	public String extractFullName(String token) {
		Object v = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("fullName");

		return (v != null) ? v.toString() : null;
	}

	public String extractRole(String token) {
		Object v = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("role");

		return (v != null) ? v.toString() : null;
	}
}
