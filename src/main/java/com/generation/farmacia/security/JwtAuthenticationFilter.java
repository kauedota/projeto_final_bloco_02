package com.generation.farmacia.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro executado UMA VEZ por requisição (OncePerRequestFilter), antes de
 * qualquer Controller.
 *
 * O que ele faz, em ordem:
 * 1) Lê o header Authorization e verifica se começa com "Bearer ".
 * 2) Extrai o token e descobre o e-mail (subject) dentro dele.
 * 3) Carrega o usuário no banco e valida o token (assinatura + expiração).
 * 4) Se estiver tudo certo, coloca o usuário autenticado no SecurityContext —
 *    é isso que faz o Spring liberar o acesso aos endpoints protegidos.
 * 5) Em qualquer erro de token, responde 401 (não autorizado).
 *
 * Requisições sem token simplesmente seguem o fluxo: quem decide se o endpoint
 * é público ou não é o SecurityConfig.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	@Autowired
	private JwtService jwtService;

	@Autowired
	private UserDetailsServiceImpl userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");
		String token = null;
		String username = null;

		try {
			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				token = authHeader.substring(7);
				username = jwtService.extractUsername(token);
			}

			// Só autentica se ainda não houver ninguém autenticado nesta requisição.
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				UserDetails userDetails = userDetailsService.loadUserByUsername(username);

				if (jwtService.validateToken(token, userDetails)) {

					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}
			}

			filterChain.doFilter(request, response);

		} catch (ExpiredJwtException | UnsupportedJwtException | MalformedJwtException | SignatureException
				| IllegalArgumentException e) {
			// Token expirado, malformado, assinatura inválida etc. -> 401
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
		}
	}

}
