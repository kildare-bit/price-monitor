# 💰 Price Monitor — API de Monitoramento de Preços

API REST em **Java 17 + Spring Boot** que monitora preços de produtos em marketplaces brasileiros usando **Selenium WebDriver**, salva o histórico e alerta quando o preço cai abaixo do alvo.

## 🛠️ Tecnologias

- Java 17
- Spring Boot 3.3
- Selenium WebDriver 4.25
- H2 Database (dev) / PostgreSQL 16 (prod)
- Maven
- Docker & Docker Compose
- Lombok

## 📁 Estrutura do Projeto

```
price-monitor/
├── src/main/java/com/kildare/pricemonitor/
│   ├── PriceMonitorApplication.java    # Classe principal
│   ├── config/
│   │   └── GlobalExceptionHandler.java # Tratamento de erros
│   ├── controller/
│   │   └── ProductController.java      # Endpoints REST
│   ├── dto/
│   │   ├── ProductRequest.java         # DTO de entrada
│   │   ├── ProductResponse.java        # DTO de saída
│   │   ├── PriceHistoryResponse.java   # DTO do histórico
│   │   └── PriceReportResponse.java    # DTO do relatório
│   ├── entity/
│   │   ├── Product.java                # Entidade produto
│   │   └── PriceHistory.java           # Entidade histórico
│   ├── repository/
│   │   ├── ProductRepository.java
│   │   └── PriceHistoryRepository.java
│   ├── scraper/
│   │   └── PriceScraper.java           # Web scraping com Selenium
│   └── service/
│       ├── ProductService.java         # Lógica de negócio
│       └── PriceScheduler.java         # Agendamento automático
├── src/main/resources/
│   └── application.yml                 # Configurações
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 🚀 Como Rodar (Passo a Passo)

### Opção A — Modo Dev (H2, mais rápido pra começar)

```bash
# 1. Clone o projeto
git clone https://github.com/SEU_USUARIO/price-monitor.git
cd price-monitor

# 2. Rode com Maven
./mvnw spring-boot:run

# Pronto! API rodando em http://localhost:8080
# Console H2 em http://localhost:8080/h2-console (JDBC URL: jdbc:h2:file:./data/pricedb)
```

### Opção B — Com Docker Compose (PostgreSQL)

```bash
# 1. Suba tudo com um comando
docker-compose up --build

# API em http://localhost:8080
# PostgreSQL em localhost:5432
```

### Pré-requisitos

- **Java 17** (JDK) — [Download Temurin](https://adoptium.net/)
- **Maven** — ou use o wrapper `./mvnw`
- **Google Chrome** instalado (para o Selenium)
- **Docker** (opcional, só pra Opção B)

## 📡 Endpoints da API

### Produtos (CRUD)

| Método   | Endpoint                       | Descrição                     |
|----------|--------------------------------|-------------------------------|
| `POST`   | `/api/products`                | Cadastrar produto             |
| `GET`    | `/api/products`                | Listar todos                  |
| `GET`    | `/api/products/active`         | Listar ativos                 |
| `GET`    | `/api/products/{id}`           | Buscar por ID                 |
| `PUT`    | `/api/products/{id}`           | Atualizar produto             |
| `PATCH`  | `/api/products/{id}/deactivate`| Desativar monitoramento       |
| `DELETE` | `/api/products/{id}`           | Deletar permanentemente       |

### Scraping

| Método | Endpoint                     | Descrição                       |
|--------|------------------------------|---------------------------------|
| `POST` | `/api/products/{id}/scrape`  | Coletar preço agora             |

### Histórico e Relatório

| Método | Endpoint                      | Descrição                      |
|--------|-------------------------------|--------------------------------|
| `GET`  | `/api/products/{id}/history`  | Histórico de preços            |
| `GET`  | `/api/products/{id}/report`   | Relatório (menor/maior preço)  |

## 🧪 Testando com cURL

### 1. Cadastrar um produto do Mercado Livre

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Headset Gamer HyperX",
    "url": "https://www.mercadolivre.com.br/COLE_A_URL_DO_PRODUTO_AQUI",
    "targetPrice": 150.00
  }'
```

### 2. Listar produtos cadastrados

```bash
curl http://localhost:8080/api/products
```

### 3. Coletar preço agora (scraping manual)

```bash
curl -X POST http://localhost:8080/api/products/1/scrape
```

### 4. Ver histórico de preços

```bash
curl http://localhost:8080/api/products/1/history
```

### 5. Ver relatório completo

```bash
curl http://localhost:8080/api/products/1/report
```

## ⏰ Scraping Automático

O sistema coleta preços automaticamente a cada **6 horas** (configurável no `application.yml`):

```yaml
scraper:
  cron: "0 0 */6 * * *"   # a cada 6 horas
  # cron: "0 */30 * * * *" # a cada 30 minutos (para testes)
```

## 🏪 Sites Suportados

O scraper detecta automaticamente o seletor CSS de preço dos seguintes sites:

- Mercado Livre
- Amazon Brasil
- Magazine Luiza / Magalu
- Americanas
- Kabum

Para outros sites, informe o `cssSelectorPrice` no cadastro do produto.

## 👨‍💻 Autor

**Kildare** — Desenvolvedor Java | Spring Boot | Selenium

## 📝 Licença

MIT License
