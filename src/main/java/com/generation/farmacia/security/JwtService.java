package com.generation.farmacia.security;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * Responsável por GERAR e VALIDAR o Token JWT.
 *
 * O JWT tem 3 partes separadas por ponto: header.payload.assinatura
 *  - header: algoritmo usado (HS256)
 *  - payload: os "claims" (subject = e-mail do usuário, iat = emissão, exp = expiração)
 *  - assinatura: hash gerado com a SECRET; garante que o token não foi adulterado.
 *
 * IMPORTANTE: a SECRET fica em application.properties (jwt.secret) e deve ser
 * trocada por variável de ambiente em produção. Nunca suba a secret real no Git.
 */
@Component
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	/** Tempo de vida do token em milissegundos (padrão: 1 hora). */
	@Value("${jwt.expiration:3600000}")
	private long expiration;

	/** Converte a secret (Base64) na chave usada para assinar/validar. */
	private Key getSignKey() {
		byte[] keyBytes = Decoders.BASE64.decode(secret);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	/** Lê todos os claims do token; se a assinatura for inválida, lança exceção. */
	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(getSignKey())
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	/** O "subject" do token é o e-mail (username) do usuário. */
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	private Boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	/** Token é válido quando pertence ao usuário informado E não está expirado. */
	public Boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	}

	private String createToken(Map<String, Object> claims, String userName) {
		return Jwts.builder()
				.setClaims(claims)
				.setSubject(userName)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSignKey(), SignatureAlgorithm.HS256)
				.compact();
	}

	/** Chamado no login, depois que usuário e senha foram confirmados. */
	public String generateToken(String userName) {
		Map<String, Object> claims = new HashMap<>();
		return createToken(claims, userName);
	}

}
