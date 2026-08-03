package com.generation.farmacia.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entidade Usuario -> tabela tb_usuarios.
 *
 * É a "identidade" do sistema: quem faz login. A senha NUNCA é gravada em texto
 * puro no banco — o UsuarioService criptografa com BCrypt antes de salvar.
 */
@Entity
@Table(name = "tb_usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "O atributo Nome é Obrigatório!")
	private String nome;

	/*
	 * O usuário é o e-mail e serve como "username" no login.
	 * unique = true evita dois cadastros com o mesmo e-mail (regra checada
	 * também no Service, para devolver um erro amigável em vez de erro de SQL).
	 */
	@NotNull(message = "O atributo Usuário é Obrigatório!")
	@Email(message = "O atributo Usuário deve ser um email válido!")
	@Column(unique = true)
	private String usuario;

	/*
	 * Tamanho mínimo de 8 caracteres na entrada. No banco o campo guarda o hash
	 * BCrypt (60 caracteres, começando com $2a$10$...).
	 */
	@NotBlank(message = "O atributo Senha é Obrigatório!")
	@Size(min = 8, message = "A Senha deve ter no mínimo 8 caracteres")
	private String senha;

	@Size(max = 5000, message = "O link da foto não pode ser maior do que 5000 caracteres")
	private String foto;

	/*
	 * Relacionamento opcional: um usuário pode ter vários produtos cadastrados.
	 * Se você não quiser esse vínculo, basta remover este atributo, os getters/setters
	 * e o atributo "usuario" da classe Produto.
	 */
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.REMOVE)
	@JsonIgnoreProperties("usuario")
	private List<Produto> produto;

	public Usuario() {
	}

	public Usuario(Long id, String nome, String usuario, String senha, String foto) {
		this.id = id;
		this.nome = nome;
		this.usuario = usuario;
		this.senha = senha;
		this.foto = foto;
	}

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

	public List<Produto> getProduto() {
		if (produto == null)
			produto = new ArrayList<>();
		return produto;
	}

	public void setProduto(List<Produto> produto) {
		this.produto = produto;
	}

}
