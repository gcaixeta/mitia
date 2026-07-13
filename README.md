# Mitia

A wrapper around LLM conversation for two intertwined purposes: talking through your most
important life goals (your *telos*), and practicing English while you do it. The theme
combines ancient Greek philosophy with a naval mind — life is a voyage of about 90 years.
Conversations are **voyages**, goals are your **telos**, English notes live in the
**logbook**, and the home screen is the **harbor**.

## Stack

- **Backend:** Spring Boot 3 (Java 21), H2 embedded database (file mode), a
  provider-agnostic LLM layer (Claude via the official Anthropic Java SDK by default, with a
  `fake` provider for offline development).
- **Frontend:** React + TypeScript + Vite, plain CSS ("Aegean voyage" theme).

## Running it

### Backend

```
cd backend
./mvnw spring-boot:run
```

Starts on `http://localhost:8080`. Uses an H2 database file at `backend/data/mitia` (created
automatically). The H2 console is available at `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:file:./data/mitia`, user `sa`, empty password).

By default the `claude` LLM provider is active and expects an `ANTHROPIC_API_KEY`
environment variable (read by the Anthropic SDK). To run without an API key, use the fake
provider instead, which echoes canned streaming replies — useful for exercising the full
pipeline (SSE streaming, logbook parsing, persistence) without a real model:

```
./mvnw spring-boot:run -Dspring-boot.run.arguments=--mitia.llm.provider=fake
```

### Frontend

```
cd frontend
npm install
npm run dev
```

Starts on `http://localhost:5173`. The Vite dev server proxies `/api/*` requests to the
backend on `:8080`, so no CORS configuration is needed.

## Layout

```
mitia/
├── backend/   # Spring Boot API
└── frontend/  # React + Vite app
```
