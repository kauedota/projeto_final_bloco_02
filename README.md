# 💊 Projeto Farmácia — Sistema de Comércio Eletrônico

<div align="center">


![Java](https://img.shields.io/badge/Java%2017-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot%203.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Insomnia](https://img.shields.io/badge/Insomnia-4000BF?style=for-the-badge&logo=insomnia&logoColor=white)

![Status](https://img.shields.io/badge/status-concluído-success?style=flat-square)
![Licença](https://img.shields.io/badge/licença-MIT-blue?style=flat-square)

</div>

Projeto Spring desenvolvido para o **Performance Goal Check — WEB-JAVA-08 — Bloco 02 (Generation Brasil)**.

---

## 📖 Sobre o projeto

API REST para um e-commerce de farmácia, com autenticação **stateless via JWT**, senhas criptografadas em **BCrypt** e documentação interativa no **Swagger**.

**Modelagem:**

- **Categoria** (1) → **Produto** (N): uma Categoria pode ter vários Produtos, e cada Produto pertence a uma Categoria.
- **Usuário**: responsável pela autenticação e pela emissão do token de acesso.

---

## 🛠️ Tecnologias

| Camada         | Tecnologia                                   |
| -------------- | -------------------------------------------- |
| Linguagem      | Java 17                                      |
| Framework      | Spring Boot 3.3.4                            |
| Persistência   | Spring Data JPA / Hibernate                  |
| Segurança      | Spring Security + JWT (jjwt 0.11.5) + BCrypt |
| Validação      | Bean Validation (Jakarta)                    |
| Documentação   | SpringDoc OpenAPI (Swagger UI)               |
| Banco de dados | MySQL 8                                      |
| Build          | Maven                                        |
| Testes de API  | Insomnia / Swagger UI                        |

---

## 📊 Linguagens do repositório

<div align="center">


![Linguagens mais usadas](https://github-readme-stats.vercel.app/api/top-langs/?username=kauedota&repo=farmacia&layout=compact&theme=tokyonight&hide_border=true)

</div>

> Substitua `username` e `repo` pelo seu usuário e pelo nome do repositório no GitHub.

---

## 🔐 Segurança (Spring Security + JWT)

Fluxo de autenticação:

1. O usuário se cadastra em `POST /usuarios/cadastrar` — a senha é criptografada com **BCrypt** antes de ir para o banco (o texto puro nunca é armazenado).
2. Em `POST /usuarios/logar`, o `AuthenticationManager` compara a senha digitada com o hash e, se bater, o `JwtService` gera um **Token JWT** (HS256, expiração de 1 hora).
3. A cada nova requisição, o `JwtAuthenticationFilter` lê o header `Authorization: Bearer <token>`, valida a assinatura e a expiração, e autentica o usuário no contexto do Spring.
4. Requisições sem token (ou com token inválido/expirado) recebem **401 Unauthorized**.

**Decisões de segurança aplicadas:**

- Sessão `STATELESS` — nenhum estado de login é guardado no servidor.
- CSRF desabilitado (não aplicável a APIs stateless sem cookies).
- Senha nunca é retornada nas respostas de login.
- E-mail `unique` no banco, com validação também na aplicação.
- A `jwt.secret` fica em `application.properties` e deve ser trocada por variável de ambiente em produção.

### Rotas públicas x protegidas

| Acesso                      | Rotas                                                        |
| --------------------------- | ------------------------------------------------------------ |
| 🔓 Públicas                  | `POST /usuarios/cadastrar`, `POST /usuarios/logar`, `/swagger-ui/**`, `/v3/api-docs/**` |
| 🔒 Protegidas (exigem token) | Todas as demais — `/usuarios/**`, `/categorias/**`, `/produtos/**` |

---

## 📁 Estrutura de pacotes

```
com.generation.farmacia
 ├── model          -> Categoria, Produto, Usuario, UsuarioLogin
 ├── repository     -> CategoriaRepository, ProdutoRepository, UsuarioRepository
 ├── controller     -> CategoriaController, ProdutoController, UsuarioController
 ├── security       -> SecurityConfig, JwtService, JwtAuthenticationFilter,
 │                     UserDetailsImpl, UserDetailsServiceImpl
 └── configuration  -> SwaggerConfig
```

---

## ⚙️ Como executar

```bash
git clone https://github.com/kauedota/farmacia.git
cd farmacia
./mvnw spring-boot:run
```

Ajuste usuário/senha do MySQL em `src/main/resources/application.properties`.
O banco `db_farmacia` é criado automaticamente na primeira execução.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/db_farmacia?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=suasenha

jwt.secret=<chave em Base64 com no mínimo 256 bits>
jwt.expiration=3600000
```

---

## 📚 Documentação (Swagger)

Com a aplicação rodando:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Para testar rotas protegidas, clique em **Authorize** e cole o token retornado no login.

---

## 🚀 Endpoints

### Usuário (`/usuarios`)

| Método | Endpoint            | Token | Descrição                             |
| ------ | ------------------- | :---: | ------------------------------------- |
| POST   | /usuarios/cadastrar |   ❌   | Cadastra um usuário (senha em BCrypt) |
| POST   | /usuarios/logar     |   ❌   | Autentica e retorna o Token JWT       |
| GET    | /usuarios/all       |   ✅   | Lista todos os usuários               |
| GET    | /usuarios/{id}      |   ✅   | Busca usuário por id                  |
| PUT    | /usuarios/atualizar |   ✅   | Atualiza um usuário                   |

### Categoria (`/categorias`)

| Método | Endpoint                | Token | Descrição                 |
| ------ | ----------------------- | :---: | ------------------------- |
| GET    | /categorias             |   ✅   | Lista todas as categorias |
| GET    | /categorias/{id}        |   ✅   | Busca categoria por id    |
| GET    | /categorias/nome/{nome} |   ✅   | Busca categorias por nome |
| POST   | /categorias             |   ✅   | Cadastra uma categoria    |
| PUT    | /categorias             |   ✅   | Atualiza uma categoria    |
| DELETE | /categorias/{id}        |   ✅   | Remove uma categoria      |

### Produto (`/produtos`)

| Método | Endpoint              | Token | Descrição                                             |
| ------ | --------------------- | :---: | ----------------------------------------------------- |
| GET    | /produtos             |   ✅   | Lista todos os produtos                               |
| GET    | /produtos/{id}        |   ✅   | Busca produto por id                                  |
| GET    | /produtos/nome/{nome} |   ✅   | Busca produtos por nome                               |
| POST   | /produtos             |   ✅   | Cadastra um produto (requer `categoria.id` existente) |
| PUT    | /produtos             |   ✅   | Atualiza um produto                                   |
| DELETE | /produtos/{id}        |   ✅   | Remove um produto                                     |

---

## 🧪 Exemplos de JSON

**Cadastro de usuário — `POST /usuarios/cadastrar`**

```json
{
  "nome": "Bruno Almeida",
  "usuario": "bruno.almeida@email.com",
  "senha": "senha1234",
  "foto": "https://i.imgur.com/bruno.jpg"
}
```

**Login — `POST /usuarios/logar`**

```json
{
  "usuario": "bruno.almeida@email.com",
  "senha": "senha1234"
}
```

Resposta (use o `token` no header `Authorization` das próximas requisições):

```json
{
  "id": 1,
  "nome": "Bruno Almeida",
  "usuario": "bruno.almeida@email.com",
  "senha": "",
  "foto": "https://i.imgur.com/bruno.jpg",
  "token": "Bearer eyJhbGciOiJIUzI1NiJ9..."
}
```

**Categoria — `POST /categorias`**

```json
{
  "nome": "Analgésicos"
}
```

**Produto — `POST /produtos`**

```json
{
  "nome": "Dipirona 500mg",
  "descricao": "Caixa com 20 comprimidos",
  "preco": 12.90,
  "foto": "https://exemplo.com/dipirona.jpg",
  "categoria": {
    "id": 1
  }
}
```

---

## 👨‍💻 Autor

Desenvolvido individualmente por **Kauê Dota** como parte do Performance Goal da Generation Brasil.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/kauedota)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/kauedota)
