# AI Employee Collaboration System

AI Employee Collaboration System is a local-first "Super Personal + AI Employee Team" platform for smart-city/government-enterprise scenarios. It helps one domain expert collaborate with multiple AI agents (intel/doc/crm/knowledge) to improve bidding analysis, document production, customer follow-up, and knowledge reuse.

## Project Overview

- Multi-agent collaboration based on AgentScope Java (`intel`, `doc`, `crm`, `knowledge`)
- Spring Boot backend with REST + WebSocket APIs
- PostgreSQL + PGVector for business data and semantic retrieval
- Redis for caching and performance support
- Local-first architecture for sensitive data handling

## Tech Stack

- Java 17
- Spring Boot 3.2.x
- AgentScope Java (Spring Boot Starter)
- PostgreSQL 15+ + PGVector
- Redis 7+
- Maven (build/runtime)

## Project Structure

```text
ai-employee-collaboration-system/
├── backend/                      # Spring Boot backend
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/aicollaboration/
│       │   ├── agent/            # AI agents, factory, pipeline, memory
│       │   ├── controller/       # REST controllers
│       │   ├── service/          # business services
│       │   ├── repository/       # data access
│       │   ├── entity/           # JPA entities
│       │   └── config/           # security/jwt/agent/web configs
│       └── main/resources/
│           ├── application.properties
│           └── db/migration/     # schema SQL
├── frontend/                     # frontend workspace (placeholder)
└── docs/                         # project documentation
```

## Quick Start

### 1) Prerequisites

- JDK 17+
- PostgreSQL 15+ (with `pgvector` extension)
- Redis 7+
- Maven 3.9+

### 2) Configure environment and database

1. Create database, e.g. `ai_collaboration`
2. Enable extensions in DB: `uuid-ossp`, `pgvector`
3. Update `backend/src/main/resources/application.properties` or use environment variables

### 3) Run backend (if Maven installed)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Default server settings:

- Port: `8080`
- Context path: `/api/v1`

## Required Environment Variables

Recommended to inject secrets via environment variables in dev/prod:

- `OPENAI_API_KEY`
- `GLM_API_KEY`
- `QWEN_API_KEY`
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (optional, if externalized)
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` (optional)
- `JWT_SECRET`

Note: Current project also supports property-based config in `application.properties`.

## Additional Docs

- Development Guide: `docs/开发指南.md`
- Deployment Guide: `docs/部署指南.md`
