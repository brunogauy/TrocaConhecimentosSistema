# Troca de Conhecimentos API

## Integrante
- Bruno Gauy Ramos – RA: 5161403

## Sobre o projeto
API REST do sistema de troca de conhecimentos. Ela trabalha com três entidades:

- **Usuário**: pessoa que participa do sistema, com nome e e-mail.
- **Habilidade**: algo que um usuário sabe ensinar ou quer aprender.
- **Troca**: liga um usuário que oferece uma habilidade a outro usuário interessado nela.

A API faz o CRUD das três entidades e responde sempre em JSON. As regras de negócio são:

- O e-mail do usuário é obrigatório e não pode se repetir.
- O nome da habilidade é obrigatório e não pode se repetir.
- Na troca, o usuário que oferece, o usuário interessado e a habilidade são obrigatórios e precisam existir.
- O usuário que oferece e o interessado não podem ser a mesma pessoa.
- Não é possível excluir um usuário ou uma habilidade que tenha troca vinculada.

## Tecnologias
- Java 21
- Jakarta Servlet API 6.0 (`@WebServlet`)
- Gson 2.11 (conversão entre objeto Java e JSON)
- java-jwt 4.4.0 da Auth0 (token de autenticação)
- JDBC com MySQL Connector/J 8.4
- MySQL 8.4
- Apache Tomcat 10.1
- Maven (empacotamento em `.war`)
- Docker Compose

## Como executar

**Pré-requisitos:** JDK 21, Maven e Docker.

A API sobe pelo `docker-compose.yml` da raiz do repositório, junto com o MySQL e o mvc. Os comandos abaixo são executados na raiz.

1. Clone o repositório:
   ```
   git clone https://github.com/brunogauy/TrocaConhecimentosSistema.git
   cd TrocaConhecimentosSistema
   ```

2. Gere os arquivos `.war`. O da API é criado em `api/deploy/ROOT.war`:
   ```
   mvn -f api/pom.xml clean package
   mvn -f mvc/pom.xml clean package
   ```

3. Suba os containers:
   ```
   docker compose up -d
   ```
   O MySQL roda o `api/init.sql` na primeira vez, criando as tabelas e os dados de teste. O Tomcat da API publica o `ROOT.war` na raiz.

4. A URL base da API é:
   ```
   http://localhost:8080/api
   ```
   Todas as rotas, menos `/api/login`, exigem token. Veja a seção [Autenticação](#autenticação).

Depois de alterar o código, rode `mvn -f api/pom.xml clean package` de novo e reinicie a API com `docker compose restart api`.

Para parar os containers: `docker compose down`. Para apagar também o banco e recriar os dados de teste: `docker compose down -v`.

### Conexão com o banco
| Campo   | Valor     |
|---------|-----------|
| Host    | localhost |
| Porta   | 3306      |
| Banco   | troca_api |
| Usuário | api_user  |
| Senha   | api123    |

Tabelas criadas pelo `init.sql`:

- **usuarios**: `id`, `nome`, `email` (único)
- **habilidades**: `id`, `nome`
- **trocas**: `id`, `usuario_oferecendo_id`, `usuario_interessado_id`, `habilidade_id` (chaves estrangeiras para `usuarios` e `habilidades`)

## Estrutura de pastas
A API fica na pasta `api/` do repositório, e o `docker-compose.yml` fica na raiz.

```
TrocaConhecimentosSistema/
├── docker-compose.yml
└── api/
    ├── README.md
    ├── init.sql
    ├── pom.xml
    └── src/main/java/br/com/api/
        ├── config/
        │   └── MysqlSingleton.java
        ├── controller/
        │   ├── BaseServlet.java
        │   ├── HabilidadeServlet.java
        │   ├── LoginServlet.java
        │   ├── TrocaServlet.java
        │   └── UsuarioServlet.java
        ├── dao/
        │   ├── HabilidadeDAO.java
        │   ├── MysqlDAO.java
        │   ├── TrocaDAO.java
        │   └── UsuarioDAO.java
        ├── filter/
        │   └── AutenticacaoFilter.java
        ├── model/
        │   ├── Habilidade.java
        │   ├── Login.java
        │   ├── Troca.java
        │   └── Usuario.java
        └── service/
            ├── HabilidadeService.java
            ├── LoginService.java
            ├── TokenService.java
            ├── TrocaService.java
            └── UsuarioService.java
```

## Camadas
A requisição passa pelas camadas nesta ordem: **Filter → Controller → Service → DAO → banco**. O Model é usado por todas as camadas.

| Camada | O que faz |
|---|---|
| **Filter** | `AutenticacaoFilter`, mapeado em `/api/*`. Libera `/api/login` e exige um token válido nas demais rotas. |
| **Controller** | Servlets mapeados em `/api/<recurso>/*`. Leem o id da URL (`getPathInfo`), convertem o corpo JSON para Model com Gson, chamam o Service e escrevem a resposta em JSON com o status HTTP. O `LoginServlet` atende `/api/login`. O `BaseServlet` guarda o que é comum a eles: `extrairId`, `lerJson`, `responder` e `responderErro`. |
| **Service** | Regras de negócio e validações. Quando uma regra é violada, lança `IllegalArgumentException` com a mensagem que vai para o cliente. |
| **DAO** | Somente SQL com `PreparedStatement` e conversão de `ResultSet` para Model. O `MysqlDAO` é a classe base e usa o `MysqlSingleton`. |
| **Model** | Classes simples com atributos, getters e setters: `Usuario`, `Habilidade` e `Troca`. |
| **Config** | `MysqlSingleton`: mantém uma única conexão JDBC e executa SELECT, INSERT (devolvendo o id gerado), UPDATE e DELETE. |

## Autenticação
A API usa token JWT assinado com HMAC256. Primeiro o cliente faz o login e recebe o token. Depois envia o token no cabeçalho de todas as outras requisições:

```
Authorization: Bearer <token>
```

O token vale por 2 horas. Depois disso é preciso fazer o login de novo.

As configurações vêm de variáveis de ambiente:

| Variável | Padrão | Para que serve |
|---|---|---|
| `API_LOGIN` | `admin` | Login aceito pela API |
| `API_SENHA` | `admin123` | Senha aceita pela API |
| `JWT_SECRET` | `segredo-troca-api` | Segredo que assina o token |

### POST /api/login

Única rota que não exige token. Aceita somente POST.

Requisição:
```json
{"login": "admin", "senha": "admin123"}
```
Resposta 200:
```json
{"token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9..."}
```
Login ou senha errados - 401:
```json
{"erro": "Login ou senha invalidos."}
```
Campos vazios - 400:
```json
{"erro": "Login e senha sao obrigatorios."}
```
JSON inválido - 400:
```json
{"erro": "JSON invalido."}
```

### Requisição sem token válido
Sem o cabeçalho, com formato errado, token inválido ou expirado, a resposta é 401 e a requisição não chega aos servlets:
```json
{"erro": "Token ausente ou invalido."}
```

## Respostas e erros
- Todas as respostas usam `Content-Type: application/json;charset=UTF-8`.
- O corpo das requisições POST e PUT deve ser JSON.
- Os erros sempre vêm no formato:
  ```json
  {"erro": "mensagem"}
  ```

| Status | Quando |
|---|---|
| 200 OK | Listagem, busca e alteração com sucesso |
| 201 Created | Cadastro com sucesso. Devolve o objeto criado com o `id` |
| 204 No Content | Exclusão com sucesso, sem corpo |
| 400 Bad Request | JSON inválido, id inválido na URL, campo obrigatório faltando ou regra de negócio violada |
| 401 Unauthorized | Token ausente ou inválido, ou login e senha errados |
| 404 Not Found | O id informado na URL não existe |
| 500 Internal Server Error | Erro inesperado, como falha de conexão com o banco |

## Endpoints

Todos os endpoints abaixo exigem o cabeçalho `Authorization: Bearer <token>` e respondem 401 sem um token válido.

### Habilidades

| Método | URL | Corpo | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/api/habilidades` | - | 200 | 500 |
| GET | `/api/habilidades/{id}` | - | 200 | 400, 404 |
| POST | `/api/habilidades` | `{"nome"}` | 201 | 400 |
| PUT | `/api/habilidades/{id}` | `{"nome"}` | 200 | 400, 404 |
| DELETE | `/api/habilidades/{id}` | - | 204 | 400, 404 |

**GET /api/habilidades** - 200
```json
[
  {"id": 1, "nome": "Java"},
  {"id": 2, "nome": "Ingles"},
  {"id": 3, "nome": "Design Grafico"}
]
```

**GET /api/habilidades/1** - 200
```json
{"id": 1, "nome": "Java"}
```
`GET /api/habilidades/999` - 404
```json
{"erro": "Habilidade nao encontrada."}
```

**POST /api/habilidades**

Requisição:
```json
{"nome": "Violão"}
```
Resposta 201:
```json
{"id": 4, "nome": "Violão"}
```
Nome repetido - 400:
```json
{"erro": "Ja existe uma habilidade com este nome."}
```

**PUT /api/habilidades/1**

Requisição:
```json
{"nome": "Java Avancado"}
```
Resposta 200:
```json
{"id": 1, "nome": "Java Avancado"}
```

**DELETE /api/habilidades/4** - 204, sem corpo.

Habilidade com troca vinculada - 400:
```json
{"erro": "Nao e possivel excluir: existem trocas vinculadas a esta habilidade."}
```

### Usuários

| Método | URL | Corpo | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/api/usuarios` | - | 200 | 500 |
| GET | `/api/usuarios/{id}` | - | 200 | 400, 404 |
| POST | `/api/usuarios` | `{"nome", "email"}` | 201 | 400 |
| PUT | `/api/usuarios/{id}` | `{"nome", "email"}` | 200 | 400, 404 |
| DELETE | `/api/usuarios/{id}` | - | 204 | 400, 404 |

**GET /api/usuarios** - 200
```json
[
  {"id": 1, "nome": "João Silva", "email": "joao@email.com"},
  {"id": 2, "nome": "Maria Souza", "email": "maria@email.com"},
  {"id": 3, "nome": "Pedro Santos", "email": "pedro@email.com"}
]
```

**GET /api/usuarios/1** - 200
```json
{"id": 1, "nome": "João Silva", "email": "joao@email.com"}
```
`GET /api/usuarios/999` - 404
```json
{"erro": "Usuario nao encontrado."}
```

**POST /api/usuarios**

Requisição:
```json
{"nome": "Ana Conceição", "email": "ana@email.com"}
```
Resposta 201:
```json
{"id": 4, "nome": "Ana Conceição", "email": "ana@email.com"}
```
E-mail repetido - 400:
```json
{"erro": "Ja existe um usuario com este email."}
```
Sem e-mail - 400:
```json
{"erro": "Email e obrigatorio."}
```

**PUT /api/usuarios/4**

Requisição:
```json
{"nome": "Ana C. Lima", "email": "ana.lima@email.com"}
```
Resposta 200:
```json
{"id": 4, "nome": "Ana C. Lima", "email": "ana.lima@email.com"}
```

**DELETE /api/usuarios/4** - 204, sem corpo.

Usuário com troca vinculada - 400:
```json
{"erro": "Nao e possivel excluir: existem trocas vinculadas a este usuario."}
```

### Trocas

| Método | URL | Corpo | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/api/trocas` | - | 200 | 500 |
| GET | `/api/trocas/{id}` | - | 200 | 400, 404 |
| POST | `/api/trocas` | `{"usuarioOferecendoId", "usuarioInteressadoId", "habilidadeId"}` | 201 | 400 |
| PUT | `/api/trocas/{id}` | `{"usuarioOferecendoId", "usuarioInteressadoId", "habilidadeId"}` | 200 | 400, 404 |
| DELETE | `/api/trocas/{id}` | - | 204 | 400, 404 |

A resposta da troca traz os ids e também os nomes do usuário que oferece, do interessado e da habilidade.

**GET /api/trocas** - 200
```json
[
  {
    "id": 1,
    "usuarioOferecendoId": 1,
    "usuarioInteressadoId": 2,
    "habilidadeId": 1,
    "usuarioOferecendo": {"id": 1, "nome": "João Silva"},
    "usuarioInteressado": {"id": 2, "nome": "Maria Souza"},
    "habilidade": {"id": 1, "nome": "Java"}
  }
]
```

**GET /api/trocas/1** - 200
```json
{
  "id": 1,
  "usuarioOferecendoId": 1,
  "usuarioInteressadoId": 2,
  "habilidadeId": 1,
  "usuarioOferecendo": {"id": 1, "nome": "João Silva"},
  "usuarioInteressado": {"id": 2, "nome": "Maria Souza"},
  "habilidade": {"id": 1, "nome": "Java"}
}
```
`GET /api/trocas/999` - 404
```json
{"erro": "Troca nao encontrada."}
```

**POST /api/trocas**

Requisição:
```json
{"usuarioOferecendoId": 3, "usuarioInteressadoId": 2, "habilidadeId": 1}
```
Resposta 201:
```json
{
  "id": 4,
  "usuarioOferecendoId": 3,
  "usuarioInteressadoId": 2,
  "habilidadeId": 1,
  "usuarioOferecendo": {"id": 3, "nome": "Pedro Santos"},
  "usuarioInteressado": {"id": 2, "nome": "Maria Souza"},
  "habilidade": {"id": 1, "nome": "Java"}
}
```
Mesmo usuário oferecendo e interessado - 400:
```json
{"erro": "Usuario oferecendo e interessado nao podem ser o mesmo."}
```
Usuário inexistente - 400:
```json
{"erro": "Usuario oferecendo informado nao existe."}
```
Habilidade inexistente - 400:
```json
{"erro": "Habilidade informada nao existe."}
```

**PUT /api/trocas/4**

Requisição:
```json
{"usuarioOferecendoId": 3, "usuarioInteressadoId": 1, "habilidadeId": 2}
```
Resposta 200:
```json
{
  "id": 4,
  "usuarioOferecendoId": 3,
  "usuarioInteressadoId": 1,
  "habilidadeId": 2,
  "usuarioOferecendo": {"id": 3, "nome": "Pedro Santos"},
  "usuarioInteressado": {"id": 1, "nome": "João Silva"},
  "habilidade": {"id": 2, "nome": "Ingles"}
}
```

**DELETE /api/trocas/4** - 204, sem corpo.

## Exemplos com curl
Faça o login e copie o valor do campo `token`:
```
curl -X POST http://localhost:8080/api/login -H "Content-Type: application/json" -d "{\"login\": \"admin\", \"senha\": \"admin123\"}"
```

Nos comandos abaixo, troque `SEU_TOKEN` pelo token copiado:
```
curl http://localhost:8080/api/usuarios -H "Authorization: Bearer SEU_TOKEN"

curl -X POST http://localhost:8080/api/habilidades -H "Authorization: Bearer SEU_TOKEN" -H "Content-Type: application/json" -d "{\"nome\": \"Musica\"}"

curl -X PUT http://localhost:8080/api/usuarios/3 -H "Authorization: Bearer SEU_TOKEN" -H "Content-Type: application/json" -d "{\"nome\": \"Pedro Santos\", \"email\": \"pedro.santos@email.com\"}"

curl -X DELETE http://localhost:8080/api/trocas/3 -H "Authorization: Bearer SEU_TOKEN"
```
