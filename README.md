# 💳 CNAB Importer

Aplicação web full-stack para importação e visualização de arquivos CNAB com movimentações financeiras de múltiplas lojas.

---

## 📋 Índice

- [Visão Geral](#visão-geral)
- [Tecnologias](#tecnologias)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Setup e Execução](#setup-e-execução)
- [Documentação da API](#documentação-da-api)
- [Testes](#testes)
- [Formato CNAB](#formato-cnab)

---

## Visão Geral

A aplicação recebe um arquivo CNAB com dados de movimentações financeiras, normaliza os dados e os persiste em um banco PostgreSQL. A interface exibe as operações agrupadas por loja com um totalizador de saldo para cada uma.

**Funcionalidades:**
- Upload de arquivo CNAB via interface web
- Parser robusto com validação de formato e tratamento de erros
- Armazenamento no PostgreSQL com migrations via Flyway
- Relatório por loja com saldo calculado (entradas − saídas)
- Expansão/colapso de detalhes por loja

---

## Tecnologias

| Camada     | Tecnologia              |
|------------|------------------------|
| Frontend   | React 18 + Vite 5      |
| Backend    | Java 17 + Spring Boot 3|
| Banco      | PostgreSQL 16          |
| Migrations | Flyway                 |
| Testes BE  | JUnit 5 + Mockito      |
| Testes FE  | Vitest + Testing Library|
| Container  | Docker + Docker Compose |
| Servidor   | Nginx (frontend)       |

---

## Estrutura do Projeto

```
cnab-importer/
├── backend/                          # API Spring Boot
│   ├── src/main/java/com/desafio/cnab/
│   │   ├── CnabImporterApplication.java
│   │   ├── config/CorsConfig.java
│   │   ├── controller/TransactionController.java
│   │   ├── dto/
│   │   │   ├── ImportResultDTO.java
│   │   │   ├── StoreReportDTO.java
│   │   │   └── TransactionDTO.java
│   │   ├── entity/
│   │   │   ├── Transaction.java
│   │   │   └── TransactionType.java
│   │   ├── repository/TransactionRepository.java
│   │   └── service/
│   │       ├── CnabParserService.java
│   │       └── TransactionService.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-test.yml
│   │   └── db/migration/V1__create_transactions_table.sql
│   ├── src/test/...                  # Testes unitários e de controller
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/                         # SPA React
│   ├── src/
│   │   ├── components/
│   │   │   ├── FileUpload.jsx        # Formulário de upload
│   │   │   ├── FileUpload.test.jsx
│   │   │   ├── StoreList.jsx         # Lista de lojas com saldo
│   │   │   ├── StoreList.test.jsx
│   │   │   └── TransactionList.jsx   # Tabela de transações
│   │   ├── hooks/useCnab.js          # Lógica de estado centralizada
│   │   ├── services/api.js           # Integração com a API
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── nginx.conf
│   ├── Dockerfile
│   └── package.json
│
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## Setup e Execução

### Pré-requisitos

- [Docker](https://docs.docker.com/get-docker/) 24+
- [Docker Compose](https://docs.docker.com/compose/) v2+

### 1. Clonar o repositório

```bash
git clone https://github.com/seu-usuario/cnab-importer.git
cd cnab-importer
```

### 2. Subir com Docker Compose (recomendado)

```bash
docker compose up --build
```

Aguarde todos os serviços iniciarem (~60s na primeira vez). Acesse:

| Serviço  | URL                          |
|----------|------------------------------|
| Frontend | http://localhost:3000        |
| Backend  | http://localhost:8080        |
| Postgres | localhost:5432               |

### 3. Executar localmente (sem Docker)

**Backend:**
```bash
# Suba apenas o Postgres via Docker
docker compose up postgres -d

# Na pasta backend:
cd backend
./mvnw spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
# Disponível em http://localhost:5173
```

---

## Documentação da API

Base URL: `http://localhost:8080/api`

---

### `POST /transactions/upload`

Importa um arquivo CNAB para o banco de dados.

**Content-Type:** `multipart/form-data`

**Parâmetro:**

| Campo | Tipo | Descrição              |
|-------|------|------------------------|
| file  | File | Arquivo CNAB (.txt)    |

**Exemplo com cURL:**
```bash
curl -X POST http://localhost:8080/api/transactions/upload \
     -F "file=@/caminho/para/CNAB.txt"
```

**Resposta (200 OK):**
```json
{
  "totalLines": 21,
  "importedCount": 21,
  "errorCount": 0,
  "message": "Importação concluída: 21 registros importados, 0 erros."
}
```

---

### `GET /transactions/stores`

Retorna todas as lojas com suas transações e o saldo total.

**Exemplo com cURL:**
```bash
curl http://localhost:8080/api/transactions/stores
```

**Exemplo com HTTPie:**
```bash
http GET http://localhost:8080/api/transactions/stores
```

**Resposta (200 OK):**
```json
[
  {
    "storeName": "BAR DO JOÃO",
    "storeOwner": "JOÃO MACEDO",
    "balance": -142.00,
    "transactions": [
      {
        "id": 1,
        "type": 3,
        "description": "Financiamento",
        "nature": "Saída",
        "sign": "-",
        "occurrenceDate": "2019-03-01",
        "occurrenceTime": "15:34:53",
        "amount": 142.00,
        "signedAmount": -142.00,
        "cpf": "096.***.***-17",
        "card": "4753****3153",
        "storeOwner": "JOÃO MACEDO",
        "storeName": "BAR DO JOÃO"
      }
    ]
  }
]
```

**Campos da resposta:**

| Campo        | Tipo      | Descrição                                    |
|--------------|-----------|----------------------------------------------|
| storeName    | string    | Nome da loja                                 |
| storeOwner   | string    | Nome do proprietário/representante           |
| balance      | number    | Saldo total (entradas − saídas)              |
| transactions | array     | Lista de transações da loja                  |

**Campos de cada transação:**

| Campo          | Tipo   | Descrição                              |
|----------------|--------|----------------------------------------|
| id             | number | ID único da transação                  |
| type           | number | Código do tipo (1–9)                   |
| description    | string | Descrição do tipo de transação         |
| nature         | string | "Entrada" ou "Saída"                   |
| sign           | string | "+" ou "-"                             |
| occurrenceDate | string | Data (ISO 8601: YYYY-MM-DD)            |
| occurrenceTime | string | Hora (HH:mm:ss)                        |
| amount         | number | Valor absoluto (já dividido por 100)   |
| signedAmount   | number | Valor com sinal aplicado               |
| cpf            | string | CPF mascarado do beneficiário          |
| card           | string | Cartão utilizado                       |
| storeOwner     | string | Nome do proprietário                   |
| storeName      | string | Nome da loja                           |

---

### `GET /transactions/stores/{storeName}`

Retorna as transações de uma loja específica.

**Exemplo:**
```bash
curl "http://localhost:8080/api/transactions/stores/BAR%20DO%20JO%C3%83O"
```

**Resposta (200 OK):** array de transações (mesmo formato acima)

---

## Testes

### Backend

```bash
cd backend
./mvnw test
```

Cobertura dos testes:
- `CnabParserServiceTest` — parsing de todas as linhas, tipos, tratamento de erros
- `TransactionServiceTest` — importação, relatório por loja, cálculo de saldo
- `TransactionControllerTest` — endpoints REST (MockMvc)

### Frontend

```bash
cd frontend
npm test               # modo watch
npm run test:coverage  # relatório de cobertura
```

Cobertura dos testes:
- `FileUpload.test.jsx` — upload, seleção de arquivo, estados de loading/erro
- `StoreList.test.jsx` — listagem, saldo, expansão de lojas

---

## Formato CNAB

Cada linha do arquivo CNAB possui 81 caracteres com o seguinte layout:

| Campo       | Início | Fim | Tamanho | Observação                     |
|-------------|--------|-----|---------|--------------------------------|
| Tipo        | 1      | 1   | 1       | Código do tipo de transação    |
| Data        | 2      | 9   | 8       | Formato YYYYMMDD               |
| Valor       | 10     | 19  | 10      | Dividir por 100 para normalizar|
| CPF         | 20     | 30  | 11      | CPF do beneficiário            |
| Cartão      | 31     | 42  | 12      | Número do cartão               |
| Hora        | 43     | 48  | 6       | Formato HHmmss (UTC-3)         |
| Dono loja   | 49     | 62  | 14      | Nome do representante          |
| Nome loja   | 63     | 81  | 19      | Nome da loja                   |

### Tipos de Transação

| Tipo | Descrição             | Natureza | Sinal |
|------|-----------------------|----------|-------|
| 1    | Débito                | Entrada  | +     |
| 2    | Boleto                | Saída    | -     |
| 3    | Financiamento         | Saída    | -     |
| 4    | Crédito               | Entrada  | +     |
| 5    | Recebimento Empréstimo| Entrada  | +     |
| 6    | Vendas                | Entrada  | +     |
| 7    | Recebimento TED       | Entrada  | +     |
| 8    | Recebimento DOC       | Entrada  | +     |
| 9    | Aluguel               | Saída    | -     |
