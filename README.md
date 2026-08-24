# budgeting — API de Orçamento com Assistente por Voz (Spring AI)

Projeto desenvolvido para o **Desafio de Projeto: Spring AI** da trilha [dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track) (DIO). A proposta original do desafio é evoluir uma API de orçamento pessoal que usa Inteligência Artificial para processar comandos de voz relacionados a transações financeiras, integrando **Spring Boot + Spring AI** com arquitetura em camadas.

---

## 📌 O que o projeto faz

A API permite registrar, listar e consultar transações financeiras (receitas e despesas) de duas formas:

1. **Por comando de voz** — o usuário envia um áudio dizendo algo como *"gastei 50 reais no mercado"*. A API transcreve o áudio em texto, um modelo de linguagem interpreta a intenção, aciona a ferramenta certa (registrar, listar ou consultar saldo), executa a ação de verdade no banco de dados, e devolve uma resposta falada.
2. **Por REST tradicional** — os mesmos casos de uso ficam expostos como endpoints HTTP comuns, para uso via Postman, front-end, etc.

O ponto central do desafio — e deste projeto — não é só "usar IA", é entender **como conectar um modelo de linguagem a uma aplicação real**, respeitando responsabilidades de cada camada: o modelo decide *o quê* fazer, mas quem executa de fato é sempre o código Java da aplicação (via Tool Calling).

### Fluxo de ponta a ponta (comando de voz)

```
Áudio (upload) 
   │
   ▼
Speech-to-Text (Whisper / OpenAI)  ──►  texto transcrito
   │
   ▼
ChatClient interpreta a intenção  ──►  decide qual ferramenta chamar
   │
   ▼
Tool Calling executa o Use Case real  ──►  cria/consulta transação no banco
   │
   ▼
ChatClient formula a resposta final
   │
   ▼
Text-to-Speech (OpenAI)  ──►  áudio de resposta
```

---

## 🛠️ Tecnologias utilizadas

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.1.1 |
| IA | Spring AI 2.0.0 (ChatClient, Tool Calling, Transcription, Speech) |
| Provedor de IA | OpenAI (`gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`) |
| Persistência | Spring Data JPA + Hibernate |
| Banco de dados | H2 em memória (padrão) — PostgreSQL via Docker Compose (opcional) |
| Boilerplate | Lombok |
| Build | Maven |
| Testes manuais | Postman |

---

## 🏗️ Arquitetura

O projeto segue arquitetura em camadas (domain → application → infrastructure), separando regra de negócio de detalhe técnico:

```
src/main/java/com/Gabriel27Oliver/budgeting/
├── domain/
│   ├── model/        → Transaction, TransactionId, TransactionType, TransactionCategory
│   ├── repository/    → TransactionRepository (contrato, sem depender de JPA)
│   └── exception/     → exceções de regra de negócio
│
├── application/
│   └── usecase/       → CreateTransactionUseCase, ListTransactionUseCase,
│                         GetTransactionUseCase, GetBalanceUseCase
│                         (usados tanto pelo REST quanto pela IA)
│
└── infrastructure/
    ├── persistence/    → TransactionEntity (JPA), TransactionJpaRepository (Spring Data),
    │                     TransactionRepositoryAdapter (liga domínio ↔ JPA)
    ├── ai/             → AiConfig (bean do ChatClient), VoiceAssistentTools (@Tool)
    └── http/           → TransactionController, VoiceCommandController,
                          GlobalExceptionHandler, DTOs
```

**Por que essa separação importa:** os `usecase` não sabem se quem os chamou foi um humano via Postman ou uma IA via Tool Calling — a mesma regra de negócio serve os dois caminhos, sem duplicação.

---

## 📡 Endpoints disponíveis

### REST — Transações

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/transactions` | Cria uma transação |
| `GET` | `/api/transactions` | Lista transações (filtros opcionais `type` e/ou `category`) |
| `GET` | `/api/transactions/categories` | Lista as categorias válidas |
| `GET` | `/api/transactions/{id}` | Busca uma transação por id |
| `GET` | `/api/transactions/balance` | Saldo geral (ou filtrado por `type`) |

### Voz

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/voice/command` | Recebe áudio (multipart, campo `audio`), devolve áudio (MP3) com a resposta falada |
| `POST` | `/api/voice/command-text` | Mesma entrada, mas devolve **JSON** (`transcribedText` + `assistantReply`) — endpoint de apoio, mais fácil de depurar sem precisar ouvir MP3 a cada teste |

### Ferramentas de IA (Tool Calling)

O `ChatClient` decide sozinho qual dessas ferramentas chamar, com base no que o usuário falou:

- **`registrarTransacao`** — cria uma nova transação (valor, tipo, categoria, descrição)
- **`listarTransacoes`** — lista transações, opcionalmente filtrando por tipo
- **`listarTransacoesPorCategoria`** — lista e soma o total de uma categoria específica (ex: "quanto eu gastei com alimentação")
- **`consultarSaldo`** — calcula o saldo atual, opcionalmente restrito a um tipo

### Categorias válidas

`CONTAS`, `ALIMENTACAO`, `FARMACIA`, `LAZER`, `STREAMING`, `JOGOS`, `SALARIO`, `FREELANCE`, `OUTROS`

---

## 🚀 Como executar

### Pré-requisitos
- JDK 25
- Uma chave de API da OpenAI ([platform.openai.com](https://platform.openai.com)), com crédito disponível

### Passo a passo

1. Clone o repositório
2. Defina a variável de ambiente com sua chave da OpenAI:
   ```bash
   export OPENAI_API_KEY="sua_chave_aqui"
   ```
   *(No IntelliJ: Run → Edit Configurations → Environment variables)*
3. Rode a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
4. A API sobe em `http://localhost:8080`, usando **H2 em memória** — nenhuma configuração extra de banco é necessária.

### Rodando com PostgreSQL real (opcional)

O projeto também está preparado para rodar com Postgres via Docker Compose, útil se você quiser persistência entre reinicializações:

1. Instale o [Docker Desktop](https://www.docker.com/products/docker-desktop)
2. No `application.properties`, comente as linhas do H2 e ajuste:
   ```properties
   spring.docker.compose.enabled=true
   spring.datasource.url=jdbc:postgresql://localhost:5433/budgeting
   spring.datasource.username=budgeting
   spring.datasource.password=budgeting
   ```
3. Rode a aplicação normalmente — o Spring Boot sobe o container do Postgres sozinho via `compose.yml`

> A porta usada é `5433` (não a padrão `5432`) de propósito — evita conflito com qualquer Postgres que já esteja instalado localmente na máquina de quem for rodar o projeto.

---

## 🧪 Como testar o fluxo principal (Postman)

**1. Endpoints REST (não usam IA, bom primeiro teste de sanidade):**

```http
POST http://localhost:8080/api/transactions
Content-Type: application/json

{
  "amount": 50.00,
  "type": "EXPENSE",
  "category": "ALIMENTACAO",
  "description": "Compras no mercado"
}
```

```http
GET http://localhost:8080/api/transactions
GET http://localhost:8080/api/transactions/balance
GET http://localhost:8080/api/transactions/categories
```

**2. Fluxo de voz (usa a API da OpenAI de verdade, consome crédito):**

- Body → `form-data` → key `audio` (tipo **File**) → selecione um `.mp3`/`.wav`/`.m4a`
- `POST http://localhost:8080/api/voice/command-text` → devolve JSON com o texto transcrito e a resposta do assistente
- `POST http://localhost:8080/api/voice/command` → devolve áudio (MP3) com a resposta falada

---

## ✅ Melhorias implementadas (evoluções sobre o projeto base)

O desafio pede pelo menos uma melhoria simples e bem explicada. Este projeto inclui várias:

1. **Validação de negócio no domínio** — `Transaction` recusa valor menor ou igual a zero e tipo nulo já no construtor, com exceções de domínio próprias (`InvalidTransactionAmountException`, `InvalidTransactionTypeException`), garantindo que nenhuma transação inválida chegue ao banco — seja vinda do REST ou da IA.
2. **Tratamento de erro centralizado** — `GlobalExceptionHandler` traduz exceções de domínio em respostas HTTP com status e mensagem consistentes, em vez de vazar stack traces pro cliente.
3. **Categorização de transações** (`TransactionCategory`) — troquei um campo de texto livre por um enum fechado. Isso impede que a IA (ou um usuário via REST) invente uma categoria diferente a cada vez para o mesmo tipo de gasto, deixando os dados mais consistentes para relatórios futuros.
4. **Consulta filtrada por categoria** — endpoint REST (`GET /api/transactions?category=`) e ferramenta de voz dedicada (`listarTransacoesPorCategoria`), que já devolve o total somado da categoria, não só a lista crua.
5. **Consulta de saldo por tipo** — `GET /api/transactions/balance?type=EXPENSE`, além do saldo geral.
6. **Busca de transação por id** — `GET /api/transactions/{id}`, com exceção própria (`TransactionNotFoundException`) quando não encontrada.
7. **Endpoint de apoio para depuração de voz** — `/api/voice/command-text` devolve JSON em vez de áudio, facilitando testar o fluxo de IA sem precisar decodificar um MP3 a cada tentativa.
8. **DTOs na borda HTTP** — `CreateTransactionRequest`/`TransactionResponse`, separados da entidade de domínio, seguindo boas práticas de arquitetura em camadas.
9. **Suporte documentado a PostgreSQL real via Docker Compose** — como alternativa ao H2, incluindo a label `org.springframework.boot.ignore` para evitar conflito entre a auto-detecção de conexão do Spring Boot e configuração manual (ver seção "O que eu aprendi" abaixo).

---

## 📚 O que eu aprendi durante o desafio

- **ChatClient e Tool Calling** — como o Spring AI conecta um modelo de linguagem a métodos Java reais: o modelo nunca executa nada sozinho, ele só decide *qual* ferramenta chamar e *com quais argumentos*; quem executa de fato é sempre a aplicação.
- **Arquitetura em camadas de verdade, não só de nome** — os mesmos `usecase` sendo chamados pelo `TransactionController` (REST) e pelo `VoiceAssistentTools` (IA) tornou muito concreto por que separar regra de negócio de "porta de entrada" importa.
- **O Docker Compose Support do Spring Boot tem um comportamento não óbvio**: quando ele detecta um serviço no `compose.yml`, a conexão que ele auto-configura tem prioridade sobre `spring.datasource.*` definidos manualmente — mesmo que estejam corretos. A label `org.springframework.boot.ignore` resolve isso, mas só descobri depois de investigar bastante (documentado nos commits/histórico do projeto).
- **Nem todo "erro de senha" é erro de senha** — passei por um caso real onde a aplicação tentava se conectar a um **PostgreSQL instalado nativamente no Windows**, sem eu saber que ele existia, competindo pela porta padrão `5432` com o container Docker. O sintoma (autenticação recusada) escondia a causa real (servidor errado).
- **Enum vs. texto livre** — trocar `category` de `String` para um `enum` (`TransactionCategory`) trouxe consistência, mas também exigiu decidir a lista completa de valores (incluindo categorias de receita, que eu tinha esquecido na primeira versão).

---

## Autor

Roneido — Desafio de Projeto Spring AI, trilha DIO.
