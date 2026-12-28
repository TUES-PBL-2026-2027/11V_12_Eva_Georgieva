# PhageMatch

**PhageMatch** е разпределена софтуерна платформа за координация на персонализирана бактериофагова терапия срещу антибиотично резистентни бактериални инфекции (AMR). Системата свързва болнични заведения със специализирани фагови биобанки, като автоматизира анализа на геномни профили (FASTA), подбора на терапевтични фагови коктейли и проследяването на логистиката при строг температурен режим (студена верига).

---

## Архитектура на системата

Проектът е проектиран на **Java 21 + Spring Boot 3** с ясно разделение на отговорностите по Clean Architecture:

* **Core API (Spring Boot 3 Web API):** Централен входен пункт за биобанки, болници, фагови щамове и терапевтични заявки (вкл. одобрение на коктейл); всички промени се записват в одит лог.
* **Bio-Compute Worker (Spring AMQP Worker):** Фонова услуга, която консумира задачи от опашка за съобщения, парсва геномни последователности (FASTA) и изчислява съвместимост между бактериален изолат и налични фаги.
* **Message Broker (RabbitMQ):** Осигурява асинхронна комуникация и устойчивост при тежки изчислителни операции.
* **Relational Database (PostgreSQL):** Релационна база данни в Трета нормална форма (3NF) с поддръжка на ACID транзакции и пълен одит на промените.
* **Reverse Proxy (Nginx):** *Планирано* — все още не е включен в `docker-compose.yml`.

---

## Покритие на учебните дисциплини

### Обектно-ориентирано програмиране (ООП)
* **Clean Architecture:** Разделение на `domain`, `application`, `infrastructure`, `api` и `worker` слоеве с обърнати зависимости (Dependency Inversion).
* **Design Patterns:**
  * **Strategy Pattern (`CocktailMatchingStrategy`):** Динамична смяна на алгоритъма за подбор на фаги (*Strict Genomic Match* срещу *Broad Host-Range Coverage*).
  * **Chain of Responsibility (`PhageValidationHandler`):** Поетапна валидация на кандидатите за коктейл (литичен цикъл $\rightarrow$ липса на токсини и резистентни гени $\rightarrow$ наличност и срок на годност).
  * **Observer / Domain Events (`DomainEvent`):** Автоматично известяване при критична заявка или нарушаване на температурния режим в студената верига.

### Бази данни (БД)
* **Нормализация (3NF):** 11 свързани таблици (`users`, `hospitals`, `biobanks`, `bacterial_isolates`, `phage_strains`, `genomic_sequences`, `therapy_requests`, `cocktail_proposals`, `cocktail_components`, `cold_chain_shipments`, `audit_logs`). Схемата се създава автоматично от JPA (`ddl-auto: update`). За `users` и `cold_chain_shipments` има домейн модел и JPA entity, но REST endpoints са *планирани*.
* **Транзакционност и интегритет:** Използване на транзакции и Optimistic Concurrency (`@Version`) при резервиране на фагови флакони за предотвратяване на двойно разпределяне.
* **Защита на чувствителни данни:** Field-level криптиране на пациентски идентификатори чрез **AES-256-GCM** (интегрирано през JPA `AttributeConverter`), **SHA-256** контролни суми за проверка на целостта на FASTA последователностите. Хеширане на пароли (BCrypt/Argon2id) и автентикация са *планирани*.
* **Одит и индексиране:** Съставни индекси върху търсените колони и автоматичен запис в `audit_logs` при всяка промяна на данни.

### Разработка на софтуер (РС)
* **Контрол на версиите:** Атомарни комити по *Conventional Commits* (`docs:`, `feat:`, `refactor:`, `test:`, `ci:`).
* **Автоматизирано тестване:** Unit тестове (JUnit 5 + Mockito) за домейна, патърните, криптографията и worker-а (`mvn test`). Integration тестове са *планирани*.
* **CI/CD Pipeline (GitHub Actions):** *Планирано*.

### Виртуализация и облачни технологии (ВОТ)
* **Контейнеризация:** `docker-compose.yml` стартира PostgreSQL 16 и RabbitMQ 3.13 с `healthcheck` сонди и `volumes`. Портовете `5432`, `5672` и `15672` са публикувани за локална разработка. Multi-stage Dockerfile за приложението (non-root) е *планиран*.
* **Мрежи:** Услугите са в `backend-net`; `frontend-net` е дефинирана за бъдещия Nginx.
* **Конфигурация и тайни:** Ключове и пароли се подават чрез `.env` (шаблон: `.env.example`, не се комитва). TLS терминиране чрез Nginx е *планирано*.

---

## Стартиране локално

Изисквания: Docker, JDK 21, Maven 3.9+.

```bash
cp .env.example .env    # задайте пароли и собствен ключ: openssl rand -base64 32
docker compose up -d
set -a && source .env && set +a
mvn spring-boot:run
```

* Swagger UI: http://localhost:8080/swagger-ui.html
* RabbitMQ Management: http://localhost:15672
* Тестове: `mvn test`

Основен поток: `POST /api/biobanks` → `POST /api/phages` → `POST /api/hospitals` → `POST /api/requests` → (worker обработва опашката `phage-analysis-queue`) → `GET /api/requests/{id}` → `POST /api/requests/{id}/approve`.
