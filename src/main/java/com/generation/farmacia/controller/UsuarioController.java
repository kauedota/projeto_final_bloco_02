package com.generation.farmacia.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.generation.farmacia.model.Usuario;
import com.generation.farmacia.model.UsuarioLogin;
import com.generation.farmacia.repository.UsuarioRepository;
import com.generation.farmacia.security.JwtService;

import jakarta.validation.Valid;

/**
 * VERSÃO SEM CAMADA SERVICE: toda a regra de negócio do Usuario está aqui
 * dentro do próprio Controller.
 *
 * PÚBLICOS  : POST /usuarios/cadastrar e POST /usuarios/logar
 * PROTEGIDOS: GET /usuarios/all, GET /usuarios/{id}, PUT /usuarios/atualizar
 *             (exigem o header Authorization: Bearer <token>)
 */
@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UsuarioController {

	@Autowired
	private UsuarioRepository usuarioRepository;

	/*
	 * Beans que vêm do SecurityConfig:
	 *  - PasswordEncoder (BCrypt): criptografa a senha antes de salvar;
	 *  - AuthenticationManager: confere usuário/senha no login;
	 *  - JwtService: gera o Token JWT devolvido no login.
	 */
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtService jwtService;

	@GetMapping("/all")
	public ResponseEntity<List<Usuario>> getAll() {
		return ResponseEntity.ok(usuarioRepository.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Usuario> getById(@PathVariable Long id) {
		return usuarioRepository.findById(id)
				.map(resposta -> ResponseEntity.ok(resposta))
				.orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
	}

	/**
	 * Cadastro (público).
	 * 1) recusa e-mail já cadastrado -> 400;
	 * 2) criptografa a senha em BCrypt (o banco nunca guarda a senha real);
	 * 3) salva e devolve 201.
	 */
	@PostMapping("/cadastrar")
	public ResponseEntity<Usuario> postUsuario(@Valid @RequestBody Usuario usuario) {

		if (usuarioRepository.findByUsuario(usuario.getUsuario()).isPresent())
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

		usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(usuario));
	}

	/**
	 * Atualização (protegida).
	 * Além de criptografar a senha, impede que um usuário assuma o e-mail de outro.
	 */
	@PutMapping("/atualizar")
	public ResponseEntity<Usuario> putUsuario(@Valid @RequestBody Usuario usuario) {

		if (usuarioRepository.findById(usuario.getId()).isEmpty())
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		Optional<Usuario> buscaUsuario = usuarioRepository.findByUsuario(usuario.getUsuario());

		if (buscaUsuario.isPresent() && !buscaUsuario.get().getId().equals(usuario.getId()))
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

		usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

		return ResponseEntity.status(HttpStatus.OK).body(usuarioRepository.save(usuario));
	}

	/**
	 * Login (público).
	 * 1) o AuthenticationManager compara a senha digitada com o hash do banco
	 *    (se estiver errada, lança BadCredentialsException -> 401);
	 * 2) busca os dados do usuário para montar a resposta;
	 * 3) gera o Token JWT — é ele que o Insomnia/front deve mandar depois em
	 *    Authorization: Bearer <token>.
	 */
	@PostMapping("/logar")
	public ResponseEntity<UsuarioLogin> autenticarUsuario(@RequestBody Optional<UsuarioLogin> usuarioLogin) {

		var credenciais = new UsernamePasswordAuthenticationToken(
				usuarioLogin.get().getUsuario(), usuarioLogin.get().getSenha());

		Authentication authentication = authenticationManager.authenticate(credenciais);

		if (authentication.isAuthenticated()) {

			Optional<Usuario> usuario = usuarioRepository.findByUsuario(usuarioLogin.get().getUsuario());

			if (usuario.isPresent()) {
				usuarioLogin.get().setId(usuario.get().getId());
				usuarioLogin.get().setNome(usuario.get().getNome());
				usuarioLogin.get().setFoto(usuario.get().getFoto());
				usuarioLogin.get().setToken("Bearer " + jwtService.generateToken(usuario.get().getUsuario()));
				usuarioLogin.get().setSenha(""); // nunca devolver a senha
				return ResponseEntity.status(HttpStatus.OK).body(usuarioLogin.get());
			}
		}

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	}

}
