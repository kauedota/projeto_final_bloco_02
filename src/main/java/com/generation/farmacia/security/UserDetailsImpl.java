package com.generation.farmacia.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.generation.farmacia.model.Usuario;

/**
 * "Tradutor" entre a nossa entidade Usuario e o modelo que o Spring Security
 * entende (UserDetails).
 *
 * O Spring Security não conhece a classe Usuario. Ele só sabe trabalhar com
 * UserDetails, que precisa responder basicamente três perguntas:
 * qual o username, qual a senha (hash) e quais as permissões (roles).
 */
public class UserDetailsImpl implements UserDetails {

	private static final long serialVersionUID = 1L;

	private String userName;
	private String password;
	private List<GrantedAuthority> authorities;

	public UserDetailsImpl(Usuario user) {
		this.userName = user.getUsuario();
		this.password = user.getSenha();
	}

	public UserDetailsImpl() {
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// Projeto sem níveis de acesso (roles). Se um dia criar ADMIN/USER,
		// é aqui que a lista de permissões seria montada.
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return userName;
	}

	// Os métodos abaixo retornam true = conta válida, não expirada, não bloqueada.
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

}
