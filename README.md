# Gravoris — Concessionária de Superesportivos

Loja online de veículos de luxo: catálogo com busca e ficha técnica, cadastro e login de clientes, carrinho e pedidos com status.
Projeto full stack com **Angular** no front-end e **API REST em Spring Boot** no back-end.

🔗 **Front-end online:** https://gravoris.vercel.app

> A versão publicada mostra o front-end. Login, carrinho e pedidos usam a API, que roda localmente (veja como rodar abaixo).

---

## Funcionalidades

- **Vitrine e catálogo** de veículos, com página de detalhes e ficha técnica
- **Busca** de veículos
- **Cadastro, login e redefinição de senha** de clientes (senhas com hash via Spring Security Crypto)
- **Carrinho e favoritos**
- **Pedidos** com itens e status, listados na área do cliente
- Rotas protegidas no front (`authGuard` / `guestGuard`)

## Tecnologias

| Camada | Stack |
|---|---|
| Front-end | Angular 21 (standalone, SSR), TypeScript |
| Back-end | Java 17, Spring Boot 4, Spring Web, Spring Data JPA, Bean Validation |
| Banco de dados | MySQL (produção) · H2 em memória (perfil `dev`) |
| Documentação | Swagger / OpenAPI (springdoc) |
| Testes | JUnit + Spring Boot Test (testes de integração dos controllers) |

## Arquitetura do back-end

API em camadas, em `backend/src/main/java/br/com/gravoris`:

```
controller/   → endpoints REST
service/      → regras de negócio
repository/   → acesso a dados (Spring Data JPA)
model/        → entidades (Produto, Cliente, Pedido, ItemPedido, Categoria, StatusPedido)
dto/          → objetos de entrada e saída da API (Request / Response)
exception/    → exceções de negócio + tratamento global de erros (GlobalExceptionHandler)
config/       → CORS
loader/       → carga inicial de dados (DataLoader)
```

### Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/produtos/vitrine` | Veículos em destaque |
| GET | `/api/produtos/busca` | Busca de veículos |
| GET | `/api/produtos/{id}` | Detalhes de um veículo |
| POST | `/api/clientes` | Cadastro de cliente |
| GET | `/api/clientes/{id}` | Dados do cliente |
| PUT | `/api/clientes/{id}` | Atualização do cliente |
| POST | `/api/clientes/login` | Login |
| POST | `/api/clientes/redefinir-senha` | Redefinição de senha |
| POST | `/api/pedidos` | Criação de pedido |
| GET | `/api/pedidos/cliente/{clienteId}` | Pedidos de um cliente |

Com a API rodando, a documentação interativa fica em **http://localhost:8080/swagger-ui.html**.

## Como rodar

### Back-end

Pré-requisitos: Java 17+.

```bash
cd backend
# sem instalar MySQL: banco H2 em memória
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Para usar MySQL, crie o banco `gravoris_db`, ajuste usuário e senha em `src/main/resources/application.properties` e rode `./mvnw spring-boot:run`.

Testes:

```bash
./mvnw test
```

### Front-end

Pré-requisitos: Node 20+.

```bash
cd frontendConcessionaria/concessionaria
npm install
npm start
```

Acesse http://localhost:4200. O front consome a API em `http://localhost:8080/api` (configurado em `src/app/core/config/api.config.ts`).

## Estrutura do repositório

```
backend/                              → API Spring Boot
frontendConcessionaria/concessionaria → aplicação Angular
```

---

Feito por **Henrique Pereira** · [LinkedIn](https://www.linkedin.com/in/henrique-pereira-47b5673b3) · [GitHub](https://github.com/henriqueps-dev)
