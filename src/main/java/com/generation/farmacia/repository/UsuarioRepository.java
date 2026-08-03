package com.generation.farmacia.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.generation.farmacia.model.Usuario;

/**
 * Repository do Usuario.
 *
 * findByUsuario -> Query Method do Spring Data JPA. O próprio Spring gera o SQL
 * (SELECT * FROM tb_usuarios WHERE usuario = ?) a partir do nome do método.
 * É usado tanto no cadastro (para checar duplicidade) quanto no login
 * (UserDetailsServiceImpl) para achar o usuário pelo e-mail.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByUsuario(String usuario);

}
