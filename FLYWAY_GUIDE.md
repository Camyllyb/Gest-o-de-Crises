# Guia de Migrations com Flyway

## Por que usar Flyway em Produção?

O projeto atualmente usa **Hibernate ORM com `database.generation=update`**, que é seguro para desenvolvimento, mas **não é recomendado em produção** porque:

1. ❌ Não controla versões do schema
2. ❌ Impossível fazer rollback
3. ❌ Difícil colaborar em equipe
4. ❌ Pode descartar dados em desenvolvimento com `drop-and-create`

**Flyway** soluciona isso com:

✅ Versionamento de schema (V1__, V2__, etc)  
✅ Migrações automáticas e idempotentes  
✅ Histórico completo de mudanças  
✅ Rollback seguro (com planejamento)  
✅ Suporta SQL e Java  

---

## Migrar para Flyway (Passo a Passo)

### 1. Adicionar dependência Flyway no pom.xml

```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-flyway</artifactId>
</dependency>
```

### 2. Criar pasta de migrations

```bash
mkdir -p src/main/resources/db/migration
```

### 3. Criar primeira migration

**Arquivo:** `src/main/resources/db/migration/V1__Initial_Schema.sql`

```sql
-- Ver arquivo V1__Initial_Schema.sql neste diretório
```

O arquivo já foi criado com todas as tabelas do sistema.

### 4. Atualizar application.properties

```properties
# Desenvolvimento (usa Hibernate para criar, Flyway para versionamento)
quarkus.hibernate-orm.database.generation=validate
quarkus.flyway.migrate-at-start=true
quarkus.flyway.baseline-on-migrate=true

# Produção (apenas Flyway)
quarkus.hibernate-orm.database.generation=validate
quarkus.flyway.migrate-at-start=true
quarkus.flyway.baseline-on-migrate=false
```

### 5. Executar migrations

```bash
# Em desenvolvimento
mvn flyway:migrate

# Em produção (automático no startup)
docker compose -f docker-compose.prod.yml up
```

---

## Operações Comuns

### Criar nova migration

1. Crie arquivo em `src/main/resources/db/migration/V2__Add_nova_coluna.sql`

```sql
-- V2__Add_nova_coluna.sql
ALTER TABLE crise ADD COLUMN prioridade INT DEFAULT 1;
```

2. Rode na próxima inicialização (automático)

### Limpar histórico (somente para NOVO banco)

```bash
mvn flyway:baseline -Dflyway.baselineVersion=0
```

### Ver histórico de migrations

```bash
# Dentro do PostgreSQL
SELECT * FROM flyway_schema_history;

# Ou via pgAdmin
```

### Rollback seguro

Flyway não permite rollback automático (design seguro).  
Para rollback, crie uma NEW migration:

```sql
-- V3__Rollback_nova_coluna.sql
ALTER TABLE crise DROP COLUMN prioridade;
```

---

## Usar em Docker

Já está pronto! O Quarkus com Flyway roda as migrations automaticamente:

```bash
# Dev (migrations rodam no startup)
docker compose up

# Prod (migrations rodam no startup)
docker compose -f docker-compose.prod.yml up -d
```

Ver log de migrations:

```bash
docker compose logs backend | grep -i flyway
```

---

## Quando usar Hibernate vs Flyway

| Situação | Usar |
|---|---|
| Desenvolvimento local | Hibernate `update` |
| Prototipagem rápida | Hibernate `update` |
| **Produção** | **Flyway** ✅ |
| **Colaboração em equipe** | **Flyway** ✅ |
| Banco com histórico crítico | Flyway |
| POC/Teste | Hibernate |

---

## Status Atual

O projeto já tem:

✅ `src/main/resources/db/migration/V1__Initial_Schema.sql` criado  
⚠️ Dependência Flyway precisa ser adicionada ao pom.xml  
⚠️ application.properties precisa ser ajustado  

Para ativar Flyway:

1. Adicione dependência ao `pom.xml`
2. Copie configurações do arquivo de exemplo `application-flyway.properties`
3. Redeploy
4. Pronto! Migrations rodam automaticamente

---

## Referência Rápida

```bash
# Criar schema via Flyway
mvn flyway:migrate

# Ver histórico
mvn flyway:info

# Limpar (cuidado!)
mvn flyway:clean

# Validate schema
mvn flyway:validate
```

---

**Recomendação Final:**

Para produção, use **Flyway** com:
- `quarkus.flyway.migrate-at-start=true`
- `quarkus.hibernate-orm.database.generation=validate`

Isso garante schema sempre atualizado e seguro! 🔒
