package com.generation.farmacia.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Coração da configuração de segurança. Aqui definimos:
 * quem entra sem token, quem precisa de token, como a senha é criptografada e
 * em que ponto o filtro JWT entra na cadeia de filtros.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private JwtAuthenticationFilter authFilter;

	/** Onde buscar o usuário: nossa implementação (@Service) que consulta o banco. */
	@Autowired
	private UserDetailsService userDetailsService;

	/**
	 * BCrypt: algoritmo de hash com salt automático e custo configurável.
	 * É one-way — não existe "descriptografar", só comparar (matches).
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/** Liga o UserDetailsService ao PasswordEncoder para validar o login. */
	@Bean
	AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDetailsService);
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}

	/** Usado pelo UsuarioService para autenticar usuário/senha no /usuarios/logar. */
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http
			/*
			 * CSRF desabilitado: a API é stateless e não usa cookies de sessão,
			 * então o ataque CSRF não se aplica aqui.
			 */
			.csrf(csrf -> csrf.disable())
			/* CORS habilitado usando a configuração padrão / @CrossOrigin dos Controllers. */
			.cors(withDefaults -> {})
			/* Sem sessão no servidor: cada requisição precisa trazer o seu token. */
			.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authenticationProvider(authenticationProvider())
			.authorizeHttpRequests(auth -> auth
					// Endpoints PÚBLICOS (não exigem token)
					.requestMatchers("/usuarios/logar").permitAll()
					.requestMatchers("/usuarios/cadastrar").permitAll()
					.requestMatchers("/error/**").permitAll()
					.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
					// Libera o preflight do CORS (o navegador envia OPTIONS sem token)
					.requestMatchers(HttpMethod.OPTIONS).permitAll()
					// TODO o resto (produtos, categorias, /usuarios/all...) exige token
					.anyRequest().authenticated())
			/*
			 * Coloca o filtro JWT ANTES do filtro padrão de usuário/senha:
			 * assim a requisição já chega autenticada pelo token.
			 */
			.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
			.httpBasic(withDefaults -> {});

		return http.build();
	}

}
