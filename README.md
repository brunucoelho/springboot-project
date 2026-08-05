# Spring Boot Essentials

Projeto de estudo em **Spring Boot** que implementa uma API REST para cadastro de estudantes (`Student`), com persistência em **MySQL** via **Spring Data JPA**. O objetivo é praticar os conceitos essenciais de uma aplicação Spring Boot: camadas de controller/repositório, mapeamento JPA, tratamento de erros e integração com banco de dados via Docker.

## Sumário

- [Tecnologias](#tecnologias)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Modelo de dados](#modelo-de-dados)
- [Configuração do banco de dados](#configuração-do-banco-de-dados)
- [Como executar](#como-executar)
- [Endpoints da API](#endpoints-da-api)
- [Exemplos de uso](#exemplos-de-uso)
- [Observações e melhorias futuras](#observações-e-melhorias-futuras)

## Tecnologias

- **Java 17**
- **Spring Boot 4.0.7** (`spring-boot-starter-parent`)
  - `spring-boot-starter-webmvc` — camada web/REST (MVC)
  - `spring-boot-starter-data-jpa` — persistência com JPA/Hibernate
  - `spring-boot-devtools` — hot reload em desenvolvimento
  - `spring-boot-starter-webmvc-test` — dependências de teste
- **MySQL** (driver `mysql-connector-j`)
- **Maven** (com Maven Wrapper — `mvnw` / `mvnw.cmd`)
- **Docker / Docker Compose** para subir o banco de dados

## Estrutura do projeto

```
src/main/java/br/com/springboot/
├── SpringBootEssentialsApplication.java   # Classe principal (entry point)
├── endpoint/
│   └── StudentEndPoint.java               # Controller REST de estudantes
├── error/
│   └── CustomErrorType.java               # DTO usado para respostas de erro
├── model/
│   ├── AbstractEntity.java                # Superclasse mapeada (id, equals/hashCode)
│   └── Student.java                       # Entidade Student
├── repository/
│   └── StudentRepository.java             # Repositório JPA (CrudRepository)
└── util/
    └── DateUtil.java                      # Utilitário de formatação de datas

src/main/resources/
└── application.properties                 # Configurações da aplicação e do datasource

docker-compose.yml                         # Sobe um container MySQL para o projeto
```

## Modelo de dados

### `AbstractEntity` (superclasse mapeada com `@MappedSuperclass`)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id`  | `long` | Chave primária, gerada automaticamente (`GenerationType.AUTO`) |

### `Student` (entidade `@Entity`, extende `AbstractEntity`)

| Campo  | Tipo     | Descrição        |
|--------|----------|------------------|
| `id`   | `long`   | Herdado de `AbstractEntity` |
| `name` | `String` | Nome do estudante |

A tabela é criada/atualizada automaticamente pelo Hibernate, pois `spring.jpa.hibernate.ddl-auto=update` está configurado em `application.properties`.

## Configuração do banco de dados

O projeto usa **MySQL** rodando em `localhost:3306`, banco `school`, conforme definido em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/school?useSSL=false
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

O `docker-compose.yml` na raiz do projeto sobe um container MySQL já compatível com essas credenciais:

```yaml
services:
  db:
    image: mysql
    container_name: mysql_springboot
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: school
    ports:
      - "3306:3306"
    volumes:
      - springboot_project:/var/lib/mysql
```

> **Atenção:** as credenciais (`root`/`root`) estão hardcoded em `application.properties` para fins de desenvolvimento local. Não utilize essa configuração em produção.

## Como executar

### Pré-requisitos

- JDK 17+
- Docker e Docker Compose

### 1. Subir o banco de dados

```bash
docker compose up -d
```

Isso inicia o container `mysql_springboot`, expondo o MySQL na porta `3306` com o banco `school` já criado.

### 2. Rodar a aplicação

Usando o Maven Wrapper (não é necessário ter o Maven instalado):

```bash
./mvnw spring-boot:run
```

No Windows:

```bash
mvnw.cmd spring-boot:run
```

A aplicação sobe por padrão na porta `8080`.

### 3. Rodar os testes

```bash
./mvnw test
```

## Endpoints da API

Base path: `/students`

| Método   | Endpoint         | Descrição                              | Corpo da requisição |
|----------|------------------|-----------------------------------------|----------------------|
| `GET`    | `/students`      | Lista todos os estudantes               | — |
| `GET`    | `/students/{id}` | Busca um estudante pelo `id`            | — |
| `POST`   | `/students`      | Cria um novo estudante                  | JSON de `Student` |
| `PUT`    | `/students`      | Atualiza um estudante existente         | JSON de `Student` (com `id`) |
| `DELETE` | `/students/{id}` | Remove um estudante pelo `id`           | — |

### Observações sobre o comportamento atual

- `GET /students/{id}`: caso o `id` não exista, o código atual retorna `CustomErrorType` com status `404 Not Found`, mas o `Optional.get()` usado em [`StudentEndPoint.java`](src/main/java/br/com/springboot/endpoint/StudentEndPoint.java:31) lança `NoSuchElementException` antes de chegar nessa verificação quando o estudante não é encontrado. Vale revisar essa lógica (ex.: usar `Optional.map/orElseGet` corretamente).
- `CustomErrorType` é retornado quando há erro de busca, contendo o campo `erroMessage`.

## Exemplos de uso

### Criar um estudante

```bash
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{"name": "Maria Silva"}'
```

**Resposta:**
```json
{
  "id": 1,
  "name": "Maria Silva"
}
```

### Listar todos os estudantes

```bash
curl http://localhost:8080/students
```

### Buscar por id

```bash
curl http://localhost:8080/students/1
```

### Atualizar um estudante

```bash
curl -X PUT http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "name": "Maria Souza"}'
```

### Remover um estudante

```bash
curl -X DELETE http://localhost:8080/students/1
```

## Observações e melhorias futuras

Este projeto é focado em fins de estudo/prática. Alguns pontos que podem ser evoluídos:

- Tratamento correto de `Optional` no endpoint de busca por `id` (evitar `NoSuchElementException`).
- Uso de DTOs para separar o modelo de persistência da API pública.
- Validação de entrada (`@Valid`, Bean Validation) nos endpoints `POST`/`PUT`.
- Externalizar credenciais sensíveis (usuário/senha do banco) via variáveis de ambiente em vez de deixá-las hardcoded em `application.properties`.
- Adicionar testes de integração para os endpoints REST.
