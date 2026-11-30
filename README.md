# Sistema de Gestão de Produtos

![CI](https://github.com/K4rlo53tc/sistema-de-gestao-de-produtos/actions/workflows/ci.yml/badge.svg)

API REST para gerir produtos (cadastrar, listar, editar e excluir), com um frontend simples em HTML, CSS e JavaScript servido pelo próprio Spring Boot.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation)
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

3. A tabela é criada automaticamente pelo Flyway no arranque (migrações em `src/main/resources/db/migration`). O perfil `dev` é o activo por defeito, com utilizador e password `postgres`. Para outras credenciais, definir `DB_USER` e `DB_PASSWORD`; para produção, `SPRING_PROFILES_ACTIVE=prod`.
4. Arrancar a aplicação:

   ```bash
   ./gradlew bootRun
   ```

5. Abrir `http://localhost:8080/` no browser.

## Testes

```bash
./gradlew test
```

Testes unitários do `ProdutoService` (JUnit 5 e Mockito) e do `ProdutoController` (`@WebMvcTest` e `MockMvc`). O GitHub Actions corre-os a cada `push`.

## Endpoints

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/produtos` | Cadastrar produto |
| GET | `/api/produtos?page=0&size=10` | Listar produtos (paginado, por defeito 10 por página) |
| GET | `/api/produtos/{id}` | Buscar por id |
| PUT | `/api/produtos/{id}` | Actualizar todos os campos |
| PATCH | `/api/produtos/{id}` | Actualizar só os campos enviados |
| DELETE | `/api/produtos/{id}` | Excluir produto |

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

- `404 Not Found`: produto inexistente.

  ```json
  { "erro": "Produto com id 999 não encontrado." }
  ```

## Estrutura

```
model       -> entidade Produto
repository  -> acesso à base de dados (Spring Data JPA)
dto         -> ProdutoRequest, ProdutoPatchRequest, ProdutoResponse
service     -> regras de negócio
controller  -> endpoints REST
exception   -> tratamento global de erros
static      -> frontend (index.html, style.css, app.js)
db/migration -> migrações Flyway
```

## Autor

CJ (Carlos Jr), estudante de Ciências da Computação, Universidade Agostinho Neto.
GitHub: [K4rlo53tc](https://github.com/K4rlo53tc)
