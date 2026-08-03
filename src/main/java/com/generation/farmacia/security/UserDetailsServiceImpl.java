package com.generation.farmacia.security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.generation.farmacia.model.Usuario;
import com.generation.farmacia.repository.UsuarioRepository;

/**
 * Serviço que o Spring Security chama para BUSCAR o usuário no banco.
 *
 * Fluxo: AuthenticationManager -> loadUserByUsername(email) -> devolve o
 * UserDetailsImpl com o hash da senha -> o Spring compara o hash com a senha
 * digitada usando o BCryptPasswordEncoder.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Override
	public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {

		Optional<Usuario> usuario = usuarioRepository.findByUsuario(userName);

		if (usuario.isPresent())
			return new UserDetailsImpl(usuario.get());

		// Usuário inexistente -> 403 (não revela se o e-mail existe ou não).
		throw new ResponseStatusException(HttpStatus.FORBIDDEN);
	}

}
