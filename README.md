# 🎮 Biblioteca de Jogos — API RESTful

API RESTful em **Java 17 + Spring Boot** com banco **MySQL**, organizada em camadas **Controller → Service → DAO**.
Trabalho da disciplina *Aplicações para Internet* (T1).

**Integrantes:** Paulo Ricardo Ribeiro (matrícula 5156188) · _Nome 2_

---

## 📌 Sobre o tema

Uma plataforma onde cada usuário monta a **sua biblioteca de jogos**: cataloga os jogos, marca em que situação
estão (quero jogar, jogando, zerado, abandonado), registra as horas jogadas e avalia os que já jogou.

| Recurso | O que faz |
|---|---|
| **Jogos** | Catálogo de jogos (título, desenvolvedora, ano, plataforma, descrição, gêneros) |
| **Gêneros** | Categorias dos jogos (RPG, Ação, Indie...) |
| **Usuários** | Pessoas que possuem uma biblioteca |
| **Biblioteca** | Jogos de cada usuário, com status e horas jogadas |
| **Avaliações** | Nota de 1 a 10 + comentário, por usuário e jogo |

---

## 🏗️ Arquitetura (MVC em camadas)

```
 Cliente (Postman / navegador)
        │  HTTP + JSON
        ▼
┌─────────────────┐   Recebe a requisição, valida o JSON (@Valid) e devolve a resposta HTTP
│   Controller    │
└────────┬────────┘
         ▼
┌─────────────────┐   Regras de negócio (duplicidade, existência de registros, status x horas...)
│    Service      │   Controla transações (@Transactional)
└────────┬────────┘
         ▼
┌─────────────────┐   Acesso direto ao banco: SQL puro com JdbcTemplate
│      DAO        │
└────────┬────────┘
         ▼
      MySQL
```

- **Model**: `records` que representam os dados (entidades, requests e respostas).
- **Exception**: exceções de negócio + `GlobalExceptionHandler`, que padroniza os erros em JSON.

### Estrutura de pastas

```
biblioteca-jogos/
├── pom.xml
├── README.md
├── database/script.sql               # script completo do banco (+ dados de exemplo)
├── docs/requests.http                # requisições prontas para testar
└── src/main
    ├── java/br/com/bibliotecajogos
    │   ├── BibliotecaJogosApplication.java
    │   ├── controller/               # GeneroController, UsuarioController, JogoController,
    │   │                             # BibliotecaController, AvaliacaoController
    │   ├── service/                  # regras de negócio
    │   ├── security/                 # JwtService, AuthInterceptor, WebConfig (token JWT)
    │   ├── dao/                      # acesso ao MySQL
    │   ├── model/                    # entidades e DTOs
    │   └── exception/                # tratamento de erros
    └── resources
        ├── static/index.html         # interface web (HTML + CSS + JS puro)
        ├── application.properties
        ├── schema.sql                # cria as tabelas ao iniciar
        └── data.sql                  # gêneros iniciais
```

---

## 🗄️ Modelo do banco de dados

```
generos (id, nome)            usuarios (id, nome, email, criado_em)
     │                               │
     │ N:N                           │ 1:N
jogo_genero (jogo_id, genero_id)     │
     │                               │
jogos (id, titulo, desenvolvedora,   │
       ano_lancamento, plataforma,   │
       descricao, criado_em)         │
     │ 1:N                           │ 1:N
     ├──────► biblioteca (id, usuario_id, jogo_id, status, horas_jogadas, adicionado_em)
     └──────► avaliacoes (id, jogo_id, usuario_id, nota, comentario, criado_em)
```

O script completo está em [`database/script.sql`](database/script.sql).

---

## ▶️ Como executar

**Pré-requisitos:** Java 17+, Maven 3.8+ e MySQL 8+ rodando.

1. Clone o repositório:
   ```bash
   git clone <URL-DO-REPOSITORIO>
   cd biblioteca-jogos
   ```
2. Configure o acesso ao MySQL em `src/main/resources/application.properties`
   (padrão: usuário `root`, senha vazia, `localhost:3306`) **ou** use variáveis de ambiente:
   ```bash
   export DB_USER=root
   export DB_PASSWORD=sua_senha
   # opcional: export DB_URL="jdbc:mysql://localhost:3306/biblioteca_jogos?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
   ```
3. Execute:
   ```bash
   mvn spring-boot:run
   ```
4. A API e a interface web sobem em **http://localhost:8080** (abra esse endereço no navegador para usar a interface). O banco `biblioteca_jogos`, as tabelas e os gêneros iniciais são criados
   automaticamente. (Se preferir, rode `database/script.sql` manualmente — ele também insere jogos e usuários de exemplo.)

---

## 🖥️ Interface web

Ao iniciar a aplicação, abra **http://localhost:8080**. A interface (`src/main/resources/static/index.html`) consome a própria API e permite:

- **Jogos:** cadastrar, editar, excluir e filtrar por título, plataforma e gênero;
- **Minha biblioteca:** escolher um usuário, adicionar jogos, mudar status e horas jogadas;
- **Avaliações:** ver a nota média de cada jogo, avaliar, editar e excluir;
- **Gêneros** e **Usuários:** cadastro completo.

As mensagens de erro da API (regras de negócio e validações) aparecem na própria tela.

---

## 📖 Documentação dos endpoints

Base URL: `http://localhost:8080/api` — todas as requisições e respostas usam `application/json`.

> 🔐 **Todas as rotas exigem token JWT**, exceto `/api/auth/registro` e `/api/auth/login`. Envie o cabeçalho `Authorization: Bearer <token>`. Sem token (ou com token inválido/expirado) a API responde **401**.

### Autenticação — `/api/auth`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/api/auth/registro` | Cria um usuário com senha (pública) | 201 |
| POST | `/api/auth/login` | Faz login e devolve o token (pública) | 200 |
| GET | `/api/auth/me` | Mostra o usuário dono do token | 200 |

Registro: `{ "nome": "Paulo", "email": "paulo@email.com", "senha": "123456" }` (senha de 6 a 72 caracteres, guardada com hash BCrypt).

Login: `{ "email": "paulo@email.com", "senha": "123456" }`
```json
{ "token": "eyJhbGciOi...", "tipo": "Bearer", "expiraEmSegundos": 7200, "usuario": { "id": 1, "nome": "Paulo", "email": "paulo@email.com" } }
```
O token vale 2 horas (`app.jwt.expiracao-segundos`) e é assinado com a chave `app.jwt.secret` (ou variável `JWT_SECRET`).

### Gêneros — `/api/generos`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/generos` | Lista todos os gêneros | 200 |
| GET | `/api/generos/{id}` | Busca um gênero | 200 |
| POST | `/api/generos` | Cria um gênero | 201 |
| PUT | `/api/generos/{id}` | Atualiza um gênero | 200 |
| DELETE | `/api/generos/{id}` | Exclui (se não estiver em uso) | 204 |

```json
{ "nome": "Metroidvania" }
```

### Usuários — `/api/usuarios`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/usuarios` | Lista usuários | 200 |
| GET | `/api/usuarios/{id}` | Busca um usuário | 200 |
| POST | `/api/usuarios` | Cria um usuário | 201 |
| PUT | `/api/usuarios/{id}` | Atualiza um usuário | 200 |
| DELETE | `/api/usuarios/{id}` | Exclui (remove também sua biblioteca e avaliações) | 204 |

```json
{ "nome": "Ana Souza", "email": "ana@email.com" }
```

### Jogos — `/api/jogos`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/jogos` | Lista jogos. Filtros opcionais: `?titulo=`, `?plataforma=`, `?generoId=` | 200 |
| GET | `/api/jogos/{id}` | Busca um jogo | 200 |
| POST | `/api/jogos` | Cadastra um jogo | 201 |
| PUT | `/api/jogos/{id}` | Atualiza um jogo | 200 |
| DELETE | `/api/jogos/{id}` | Exclui um jogo (e seus itens de biblioteca/avaliações) | 204 |

Corpo do POST/PUT:
```json
{
  "titulo": "The Witcher 3",
  "desenvolvedora": "CD Projekt Red",
  "anoLancamento": 2015,
  "plataforma": "PC",
  "descricao": "RPG de mundo aberto.",
  "generoIds": [1, 3]
}
```

Resposta (201):
```json
{
  "id": 1,
  "titulo": "The Witcher 3",
  "desenvolvedora": "CD Projekt Red",
  "anoLancamento": 2015,
  "plataforma": "PC",
  "descricao": "RPG de mundo aberto.",
  "generos": [ { "id": 2, "nome": "Aventura" }, { "id": 3, "nome": "RPG" } ],
  "criadoEm": "2025-12-30T10:15:00"
}
```

Exemplo de filtro: `GET /api/jogos?plataforma=PC&generoId=3`

### Biblioteca do usuário

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/usuarios/{usuarioId}/biblioteca` | Lista os jogos do usuário. Filtro opcional: `?status=JOGANDO` | 200 |
| GET | `/api/biblioteca/{id}` | Busca um item da biblioteca | 200 |
| POST | `/api/biblioteca` | Adiciona um jogo à biblioteca | 201 |
| PUT | `/api/biblioteca/{id}` | Atualiza status e horas jogadas | 200 |
| DELETE | `/api/biblioteca/{id}` | Remove o jogo da biblioteca | 204 |

Status possíveis: `QUERO_JOGAR`, `JOGANDO`, `ZERADO`, `ABANDONADO`.

POST:
```json
{ "usuarioId": 1, "jogoId": 1, "status": "JOGANDO", "horasJogadas": 12.5 }
```
PUT:
```json
{ "status": "ZERADO", "horasJogadas": 85 }
```

### Avaliações

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/jogos/{jogoId}/avaliacoes` | Lista as avaliações de um jogo | 200 |
| GET | `/api/jogos/{jogoId}/avaliacoes/resumo` | Nota média e total de avaliações | 200 |
| GET | `/api/avaliacoes/{id}` | Busca uma avaliação | 200 |
| POST | `/api/avaliacoes` | Cria uma avaliação | 201 |
| PUT | `/api/avaliacoes/{id}` | Altera nota/comentário | 200 |
| DELETE | `/api/avaliacoes/{id}` | Exclui uma avaliação | 204 |

POST:
```json
{ "jogoId": 1, "usuarioId": 1, "nota": 10, "comentario": "Obra-prima!" }
```
PUT:
```json
{ "nota": 9, "comentario": "Ainda excelente." }
```
Resumo:
```json
{ "jogoId": 1, "media": 9.5, "totalAvaliacoes": 2 }
```

---

## 🧠 Regras de negócio (camada Service)

- **Gênero:** nome único; não pode ser excluído se algum jogo o utiliza.
- **Usuário:** e-mail único (comparado em minúsculas).
- **Jogo:** não pode haver o mesmo título na mesma plataforma; ao menos um gênero; todos os gêneros informados precisam existir; ano de lançamento não pode passar de *ano atual + 2*.
- **Biblioteca:** usuário e jogo precisam existir; o mesmo jogo não entra duas vezes na biblioteca do usuário; jogo `QUERO_JOGAR` não pode ter horas jogadas.
- **Avaliação:** só avalia quem tem o jogo na biblioteca com status diferente de `QUERO_JOGAR`; um usuário avalia cada jogo uma única vez; nota entre 1 e 10.

## ⚠️ Padrão de erros

Todos os erros seguem o mesmo formato:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "detalhes": ["nota: A nota máxima é 10"],
  "timestamp": "2025-12-30T10:20:00"
}
```

| Código | Quando acontece |
|---|---|
| 400 | Validação do JSON, regra de negócio violada, parâmetro inválido |
| 401 | Token ausente/inválido/expirado ou login incorreto |
| 404 | Recurso não encontrado |
| 409 | Registro duplicado ou em uso |
| 500 | Erro inesperado no servidor |

---

## 🧪 Como testar

- Importe/abra o arquivo [`docs/requests.http`](docs/requests.http) no **IntelliJ**, ou no **VS Code** (extensão *REST Client*), e execute as requisições em ordem; ou
- Reproduza as chamadas no **Postman** usando os exemplos acima.

## 🛠️ Tecnologias

Java 17 · Spring Boot 3.3 (Web, JDBC, Validation) · JWT (java-jwt) · BCrypt · MySQL 8 · Maven
