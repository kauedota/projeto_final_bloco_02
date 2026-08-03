package com.generation.farmacia.model;

/**
 * Classe auxiliar (DTO) usada apenas no endpoint POST /usuarios/logar.
 *
 * Entrada: { "usuario": "email@email.com", "senha": "12345678" }
 * Saída:   os mesmos dados + o campo "token" com o JWT gerado.
 *
 * Não é uma @Entity: não existe tabela para ela no banco.
 */
public class UsuarioLogin {

	private Long id;
	private String nome;
	private String usuario;
	private String senha;
	private String foto;
	private String token;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

}
