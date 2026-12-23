# 🔐 auth-java

API de autenticação com Java 21 e Spring Boot, criada para estudo de back-end.

## Funcionalidades
- Cadastro e login com senha em hash BCrypt
- Access token JWT (15 min)
- Refresh token com rotação (7 dias) e logout
- Recuperação de senha com token de uso único (15 min), com envio de e-mail simulado no console
- Permissões por papel (`USER` e `ADMIN`)

## Tecnologias
Spring Boot 3.5, Spring Security, Spring Data JPA, H2, JJWT e Maven.

## Como rodar
Requisitos: Java 21 e Maven.

```bash
cp .env.example .env   # edite os valores
set -a; source .env; set +a
mvn spring-boot:run
```

No PowerShell, defina cada variável com `$env:NOME="valor"` antes de rodar o Maven.

A API sobe em `http://localhost:8080`.

## Endpoints
| Método | Rota | Acesso | Corpo |
|---|---|---|---|
| POST | `/auth/register` | público | `email`, `password` |
| POST | `/auth/login` | público | `email`, `password` |
| POST | `/auth/refresh` | público | `refreshToken` |
| POST | `/auth/logout` | público | `refreshToken` |
| POST | `/auth/forgot-password` | público | `email` |
| POST | `/auth/reset-password` | público | `token`, `newPassword` |
| GET | `/me` | autenticado | |
| GET | `/admin/users` | `ADMIN` | |

Exemplo:

```bash
curl -X POST localhost:8080/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@exemplo.com","password":"sua-senha"}'

curl localhost:8080/me -H "Authorization: Bearer SEU_ACCESS_TOKEN"
```

## Estrutura
Código em `src/main/java/com/exemplo/auth`: controllers (HTTP), `AuthService` (regras), repositories (banco), `SecurityConfig` e `JwtFilter` (segurança).

## Próximos passos
- [ ] Testes automatizados
- [ ] Limite de tentativas de login
- [ ] Envio real de e-mail
- [ ] PostgreSQL com migrations

---

## 👤 Autor

Feito por **Matheus** — [@MathOli-Dev](https://github.com/MathOli-Dev)

Projeto desenvolvido para praticar desenvolvimento back-end em Java.
