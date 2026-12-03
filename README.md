# Arasaka Registry — Cyberpunk 2077 Biometric & SOC Asset Terminal

Aplicação web full-stack desenvolvida em **Java 21 + Spring Boot 3.5**, inspirada no universo de **Cyberpunk 2077 (Arasaka Corporation)**, para cadastro, geração/validação de HWID de chips SOC e gerenciamento administrativo de ativos biométricos.

---

## Principais Funcionalidades

- **Terminal Público de Registro (`/`):**
  - Dossiê biométrico em tempo real que pré-visualiza os dados e retrato do ativo enquanto o operador preenche o formulário.
  - Geração automática de **HWID hexadecimal** (`XXXX-XXXX-XXXX-XXXX-VV`) com dois dígitos verificadores posicionais (`HwidGenerator`).
- **Painel Administrativo Protegido (`/admin`):**
  - Autenticação real via **Spring Security** (`BCrypt`, sessão, CSRF token e página `/login`).
  - Indicadores em tempo real (total de ativos, acessos restritos, fabricante líder), filtros por classe/nível/busca, modal de **edição (`PUT`)** e confirmação de **exclusão (`DELETE`)**.
- **API REST Validada e Segura:**
  - DTOs em Java `record` (`CidadaoRequestDTO` / `CidadaoResponseDTO`) sem expor campos internos (`password`, `role`).
  - Validação com Jakarta Bean Validation e tratamento global de erros (`@RestControllerAdvice`).

---

## Tecnologias Utilizadas

- **Backend:** Java 21, Spring Boot 3.5.3, Spring Web, Spring Data JPA, Spring Security, Bean Validation
- **Frontend:** Thymeleaf, HTML5, CSS3 (tema Arasaka chanfrado + grid tático), JavaScript ES6+
- **Banco de Dados:** PostgreSQL (produção/Docker) e H2 em modo PostgreSQL (perfil `dev` e testes)
- **Build & Testes:** Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit 5, Spring MockMvc, Docker & Docker Compose

---

## Como Executar Localmente

### Opção 1 — Modo rápido sem banco externo (Perfil `dev` com H2)
Requer apenas **Java 21** instalado (não precisa instalar Maven nem PostgreSQL):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Acesse:
- Terminal Público: `http://localhost:8080`
- Painel Administrativo: `http://localhost:8080/admin` (usuário padrão: `admin` / senha: `arasaka2077`)

### Opção 2 — Docker Compose (App + PostgreSQL)
1. Copie `.env.example` para `.env` e ajuste as senhas se desejar.
2. Execute:
   ```powershell
   docker compose up --build
   ```

---

## Testes Automatizados

```powershell
.\mvnw.cmd test
```

A suíte cobre:
- `HwidGeneratorTest`: formato, prevenção de colisão com modelo vazio e validação de dígitos verificadores.
- `CidadaoServiceTest`: cadastro, atualização preservando HWID, buscas com nomes duplicados e estatísticas.
- `CidadaoControllerSecurityTest`: validação de entrada (`400`), bloqueio de rotas administrativas sem autenticação e fluxo autenticado completo (`GET`, `PUT`, `DELETE`).

---

## Autor

- **Daniel Mata Reis (Ikarus)** — [GitHub](https://github.com/IkarusRK)
