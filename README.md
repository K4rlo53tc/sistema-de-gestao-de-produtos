# Sistema de Gestão de Produtos

![CI](https://github.com/K4rlo53tc/sistema-de-gestao-de-produtos/actions/workflows/ci.yml/badge.svg)

API REST para gerir produtos (cadastrar, listar, editar e excluir), protegida com autenticação JWT, e com um frontend simples em HTML, CSS e JavaScript servido pelo próprio Spring Boot.

![Ecrã de produtos](docs/ecra-produtos.png)

![Documentação Swagger](docs/swagger.png)

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation)
- Spring Security e JWT (OAuth2 Resource Server)
- Swagger / OpenAPI (springdoc)
- PostgreSQL
- Flyway
- Gradle
- Lombok
- HTML, CSS e JavaScript (sem frameworks)
- JUnit 5, Mockito e MockMvc
- GitHub Actions

## Como correr

1. Instalar Java 21 e PostgreSQL.
2. Criar a base de dados:

   ```sql
   CREATE DATABASE db_sistema_gestao_produtos;
   ```

3. As tabelas são criadas automaticamente pelo Flyway no arranque (migrações em `src/main/resources/db/migration`). O perfil `dev` é o activo por defeito, com utilizador e password `postgres`. Para outras credenciais, definir `DB_USER` e `DB_PASSWORD`; para produção, `SPRING_PROFILES_ACTIVE=prod`.
4. Em produção, definir também `JWT_SECRET` com pelo menos 32 caracteres. Em `dev` existe um valor por defeito, que nunca deve ser usado em produção.
5. Arrancar a aplicação:

   ```bash
   ./gradlew bootRun
   ```

6. Abrir `http://localhost:8080/` no browser, criar uma conta no ecrã de login e entrar.

## Documentação da API (Swagger)

Com a aplicação a correr, a documentação interactiva está em `http://localhost:8080/swagger-ui.html`.

Para testar os endpoints de produtos:

1. Em `POST /api/auth/login`, fazer login e copiar o valor do `token`.
2. Clicar em **Authorize**, colar o token (sem escrever "Bearer") e confirmar.
3. Executar os pedidos com **Try it out**.

A especificação OpenAPI em JSON fica em `/v3/api-docs`.

## Testes

```bash
./gradlew test
```

| Classe de teste | O que cobre |
|-----------------|-------------|
| `ProdutoServiceTest` | Regras do `ProdutoService` (JUnit 5 e Mockito) |
| `ProdutoControllerTest` | Respostas HTTP do `ProdutoController`: 404, 400 e 201 (`@WebMvcTest` e `MockMvc`) |
| `AuthServiceTest` | Registo (hash BCrypt e papel `USER`, username repetido) e login (token, password errada, utilizador inexistente) |
| `ProdutoSegurancaTest` | Regras de acesso do `DELETE` com a `SecurityConfig` real: sem token 401, `USER` 403, `ADMIN` 204 |

O GitHub Actions corre-os a cada `push` e em cada Pull Request.

## Autenticação

A API usa tokens JWT (HS256, validade de 60 minutos). As passwords são guardadas com BCrypt. Todos os endpoints `/api/produtos` exigem o cabeçalho:

```
Authorization: Bearer <token>
```

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/auth/registar` | Criar conta (devolve 201) |
| POST | `/api/auth/login` | Autenticar (devolve o token) |

Exemplo de corpo (registar e login):

```json
{ "username": "cj", "password": "123456" }
```

Resposta do login:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

No frontend, o token fica guardado no `localStorage` e é enviado em cada pedido. Se expirar, o utilizador volta ao ecrã de login.

### Papéis

| Papel | Permissões |
|-------|-----------|
| `USER` | Listar, buscar, cadastrar e editar produtos. É o papel de quem se regista. |
| `ADMIN` | Tudo o que o `USER` pode, mais excluir produtos (`DELETE /api/produtos/{id}`). |

O papel vai dentro do token (claim `papel`), por isso só muda quando o utilizador volta a fazer login. O registo cria sempre contas `USER`; para promover um utilizador a administrador, executar na base de dados:

```sql
UPDATE utilizador SET papel = 'ADMIN' WHERE username = 'nome_do_utilizador';
```

No frontend, o botão Excluir só aparece aos administradores, mas quem faz a verificação real é o servidor.

## Endpoints de produtos

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/produtos` | Cadastrar produto |
| GET | `/api/produtos?page=0&size=10` | Listar produtos (paginado, por defeito 10 por página) |
| GET | `/api/produtos/{id}` | Buscar por id |
| PUT | `/api/produtos/{id}` | Actualizar todos os campos |
| PATCH | `/api/produtos/{id}` | Actualizar só os campos enviados |
| DELETE | `/api/produtos/{id}` | Excluir produto (só `ADMIN`) |

A listagem devolve uma página: `content` (os produtos), `totalElements`, `totalPages` e `number` (página actual, a começar em 0).

### Exemplo de corpo (POST e PUT)

```json
{
  "nome": "Teclado Mecânico",
  "descricao": "Teclado com switches azuis e luz RGB",
  "preco": 25000.00,
  "quantidade": 15,
  "categoria": "Periféricos"
}
```

### Respostas de erro

- `400 Bad Request`: erros de validação, por campo.

  ```json
  { "nome": "O Nome é Obrigatório.", "preco": "O Preço deve ser superior a zero." }
  ```

- `401 Unauthorized`: token em falta ou inválido, ou credenciais erradas no login.

  ```json
  { "erro": "Utilizador ou password inválidos." }
  ```

- `403 Forbidden`: o utilizador não tem permissão para a operação (por exemplo, `USER` a excluir).

  ```json
  { "erro": "Não tens permissão para esta operação." }
  ```

- `400 Bad Request` também para um campo de ordenação inválido (`?sort=xyz`):

  ```json
  { "erro": "Campo de ordenação inválido: xyz" }
  ```

- `404 Not Found`: produto inexistente.

  ```json
  { "erro": "Produto com id 999 não encontrado." }
  ```

- `409 Conflict`: nome de utilizador já existe.

  ```json
  { "erro": "O nome de utilizador já existe" }
  ```

## Estrutura

```
model       -> entidades Produto e Utilizador
repository  -> acesso à base de dados (Spring Data JPA)
dto         -> pedidos e respostas (produtos e autenticação)
service     -> regras de negócio, AuthService e TokenService
controller  -> endpoints REST (produtos e autenticação)
config      -> SecurityConfig (JWT, rotas protegidas)
exception   -> tratamento global de erros
static      -> frontend (index.html, login.html, style.css, app.js, login.js)
db/migration -> migrações Flyway
```

## Autor

CJ (Carlos Jr), estudante de Ciências da Computação, Universidade Agostinho Neto.
GitHub: [K4rlo53tc](https://github.com/K4rlo53tc)