# Troca de Conhecimentos

## Integrante
- Bruno Gauy Ramos – RA: 5161403

## Sobre o projeto
Sistema que funciona como um mural de trocas: cada pessoa se cadastra, as habilidades são registradas e as trocas ligam quem oferece uma habilidade a quem tem interesse nela.

- **Usuário**: quem participa do sistema, com nome e e-mail.
- **Habilidade**: algo que um usuário sabe ensinar ou quer aprender.
- **Troca**: liga um usuário que oferece uma habilidade a outro usuário interessado nela.

O repositório tem dois projetos:

- **api/**: API REST que aplica as regras de negócio, acessa o banco e responde em JSON.
- **mvc/**: aplicação web com as telas em JSP, que consome a API.

## Fluxo

```
tela JSP -> Servlet -> Service -> DAO -> API -> MySQL
|______________ mvc _______________|
```

1. A tela JSP envia a requisição para um Servlet.
2. O Servlet chama o Service, que aplica as validações.
3. O DAO faz a chamada HTTP para a API e converte o JSON em objetos.
4. A API processa o pedido e grava ou consulta os dados no MySQL.

O `mvc` não acessa o banco diretamente. O endereço da API é lido da variável de ambiente `API_URL` (padrão `http://localhost:8080/api`).

## Login e token

A API só responde a quem apresenta um token JWT. O token é obtido em `POST /api/login` com login e senha, vale por 2 horas e é enviado no cabeçalho `Authorization: Bearer <token>`. Sem ele, a resposta é 401.

O `mvc` faz esse login sozinho na primeira chamada, guarda o token em memória e, se a API responder 401, faz o login de novo e repete a requisição. As telas não pedem senha.

| Variável | Padrão | Usada por |
|---|---|---|
| `API_LOGIN` | `admin` | api e mvc |
| `API_SENHA` | `admin123` | api e mvc |
| `JWT_SECRET` | `segredo-troca-api` | api |

Para usar outros valores, defina as variáveis de ambiente antes de rodar `docker compose up -d`.

## Estrutura de pastas

```
TrocaConhecimentosSistema/
├── docker-compose.yml
├── README.md
├── api/
│   ├── README.md
│   ├── init.sql
│   ├── pom.xml
│   └── src/main/java/br/com/api/
│       ├── config/       # conexão com o MySQL
│       ├── controller/   # Servlets que recebem e devolvem JSON
│       ├── dao/          # comandos SQL
│       ├── filter/       # exige o token nas rotas da API
│       ├── model/        # Usuario, Habilidade, Troca e Login
│       └── service/      # regras de negócio, login e token
└── mvc/
    ├── pom.xml
    └── src/main/
        ├── java/br/com/mvc/
        │   ├── config/       # endereço e login da API
        │   ├── controller/   # Servlets das telas
        │   ├── dao/          # chamadas à API
        │   ├── model/        # Usuario, Habilidade e Troca
        │   └── service/      # regras de negócio
        └── webapp/
            ├── css/
            ├── WEB-INF/
            │   ├── jsp/      # telas
            │   └── web.xml
            └── index.jsp
```

## Como rodar

**Pré-requisitos:** Docker e Maven (com JDK 21). As portas 3306, 8080 e 8081 precisam estar livres.

Na raiz do repositório:

1. Gere os dois arquivos `.war`:
   ```
   mvn -f api/pom.xml clean package
   mvn -f mvc/pom.xml clean package
   ```

2. Suba o MySQL, a API e o mvc:
   ```
   docker compose up -d
   ```

Na primeira execução, o MySQL cria as tabelas e os dados de teste a partir de `api/init.sql`. Aguarde alguns segundos antes de acessar.

Para parar os containers:
```
docker compose down
```

Para parar e apagar também os dados do banco:
```
docker compose down -v
```

## URLs

| Aplicação | URL |
|---|---|
| Telas (mvc) | http://localhost:8081/mvc/ |
| API | http://localhost:8080/api/... |

Recursos da API: `/api/usuarios`, `/api/habilidades` e `/api/trocas`.

Os endpoints da API estão documentados em [api/README.md](api/README.md).
