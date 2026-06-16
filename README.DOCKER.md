# Configuração Docker - Sistema de Gestão de Crises

## 📋 Visão Geral

Este projeto usa Docker e Docker Compose para facilitar o desenvolvimento e deploy em produção. A configuração está dividida em dois modos:

- **Desenvolvimento (dev)**: Com hot reload, debug remoto, pgAdmin e volumes montados
- **Produção (prod)**: Com multi-stage build, otimizações de segurança e performance

---

## 🛠️ Pré-requisitos

- Docker 24.0+
- Docker Compose 2.0+
- Git

**Verificar instalação:**

```bash
docker --version
docker compose version
```

---

## 🚀 Desenvolvimento

### 1. Iniciar o ambiente

```bash
docker compose up --build
```

**Tempo de boot esperado:** 1-2 minutos (primeira execução)

### 2. Acessos em desenvolvimento

| Serviço        | URL                      | Descrição |
|---|---|---|
| **API REST**   | http://localhost:8080    | Backend Quarkus |
| **Debug Remoto** | localhost:5005          | Para IDE (JetBrains, VS Code) |
| **PostgreSQL** | localhost:5432           | Banco de dados |
| **pgAdmin**    | http://localhost:5050    | Interface gráfica PostgreSQL |

### 3. Login pgAdmin

- **Email:** admin@admin.com
- **Senha:** admin

### 4. Cadastrar servidor PostgreSQL no pgAdmin

1. Abra http://localhost:5050
2. Clique em "Add New Server" (ou "Object" → "Register" → "Server")
3. Preencha na aba **"General"**:
   - **Name:** PostgreSQL Dev (ou qualquer nome)

4. Preencha na aba **"Connection"**:
   - **Host name/address:** `postgres` (nome do serviço no docker-compose)
   - **Port:** `5432`
   - **Maintenance database:** `postgres`
   - **Username:** `postgres`
   - **Password:** `postgres`
   - **Save password?** ✓ (marcar)

5. Clique em "Save"

6. Acesse a base de dados:
   - Expanda "Servers" → "PostgreSQL Dev" → "Databases" → "gestao_crises"
   - Você verá as tabelas: usuario, perfil, crise, etc.

### 5. Testar a API

**Login:**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@email.com",
    "senha": "123456"
  }'
```

**Resposta esperada:**

```json
{
  "token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...",
  "nome": "Admin do Sistema",
  "email": "admin@email.com",
  "perfil": "ADMIN"
}
```

### 6. Listar crises (autenticado)

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@email.com","senha":"123456"}' | jq -r '.token')

curl http://localhost:8080/crises \
  -H "Authorization: Bearer $TOKEN"
```

### 7. Debug Remoto em VS Code

1. Abra VS Code
2. Vá em **Run** → **Add Configuration** (ou `.vscode/launch.json`)
3. Configure debugger:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "name": "Debug Quarkus Remote",
      "type": "java",
      "request": "attach",
      "hostName": "localhost",
      "port": 5005,
      "preLaunchTask": "docker:compose:up"
    }
  ]
}
```

4. Defina um breakpoint no seu código
5. Clique em **Run** → **Start Debugging** (F5)
6. A execução pausará no breakpoint

### 8. Hot Reload em Desenvolvimento

Toda mudança no código Java é automaticamente recompilada e recarregada. Basta salvar o arquivo!

```
[INFO] Build complete
[INFO] Listening on: http://0.0.0.0:8080
```

### 9. Ver logs em tempo real

```bash
# Todos os serviços
docker compose logs -f

# Apenas backend
docker compose logs -f backend

# Apenas PostgreSQL
docker compose logs -f postgres
```

### 10. Parar o ambiente

```bash
docker compose down
```

**Com volumes limpos (cuidado!):**

```bash
docker compose down -v
```

---

## 🔒 Produção

### 1. Preparar arquivo .env

```bash
cp .env.example .env
```

Edite `.env` com valores reais:

```env
POSTGRES_DB=gestao_crises
POSTGRES_USER=postgres
POSTGRES_PASSWORD=sua-senha-super-segura-aqui

# Opcional (já tem defaults)
# QUARKUS_HTTP_HOST=0.0.0.0
# QUARKUS_HTTP_PORT=8080
```

**Gerar senha segura (exemplo):**

```bash
openssl rand -base64 32
```

### 2. Iniciar em produção

```bash
docker compose -f docker-compose.prod.yml up --build -d
```

**Flags:**
- `-f docker-compose.prod.yml`: Usa arquivo de produção
- `--build`: Reconstrói as imagens
- `-d`: Roda em background

### 3. Acessos em produção

| Serviço    | URL                  |
|---|---|
| **API REST** | http://seu-servidor:8080 |

**Nota:** PostgreSQL e debug remoto NÃO são expostos publicamente.

### 4. Ver logs

```bash
# Logs em tempo real
docker compose -f docker-compose.prod.yml logs -f backend

# Últimas 100 linhas
docker compose -f docker-compose.prod.yml logs --tail 100 backend
```

### 5. Parar ambiente

```bash
docker compose -f docker-compose.prod.yml down
```

**Volumes persistem:**

```bash
# Listar volumes
docker volume ls | grep gestao-crises

# Remover volume (apaga dados!)
docker volume rm gestao-crises_postgres_prod_data
```

---

## 🛡️ Acessar PostgreSQL em Produção

### Opção 1: Docker Exec (Recomendado)

```bash
docker exec -it gestao-crises-postgres-prod \
  psql -U postgres -d gestao_crises
```

**Comandos úteis no psql:**

```sql
-- Listar tabelas
\dt

-- Ver estrutura de uma tabela
\d usuario

-- Ver todos os usuários
SELECT id, nome, email, ativo FROM usuario;

-- Ver todas as crises
SELECT id, titulo, status, gravidade FROM crise;

-- Sair
\q
```

### Opção 2: Túnel SSH com DBeaver/Beekeeper Studio

Para acesso remoto seguro via SSH:

1. Configure SSH forwarding no seu servidor
2. Conecte com ferramenta GUI via túnel

**Exemplo com ssh:**

```bash
ssh -L 5432:localhost:5432 seu-usuario@seu-servidor
```

Depois conecte em `localhost:5432` como se fosse local.

### Opção 3: pgAdmin Temporário (Não recomendado em produção)

Se precisar usar pgAdmin temporariamente, adicione ao `docker-compose.prod.yml`:

```yaml
pgadmin:
  image: dpage/pgadmin4:latest
  environment:
    PGADMIN_DEFAULT_EMAIL: admin@admin.com
    PGADMIN_DEFAULT_PASSWORD: seu-admin-password-aqui
  ports:
    - "5050:80"  # Acesso apenas local, ou use VPN
  networks:
    - gestao-crises-prod-network
```

**⚠️ CUIDADO:** Nunca exponha pgAdmin publicamente. Use apenas com VPN ou acesso restrito.

---

## 📊 Verificar Saúde

### Health Check da API

```bash
# Dev
curl http://localhost:8080/health

# Prod
curl http://seu-servidor:8080/health
```

### Listar containers

```bash
docker ps -a --filter "label=com.docker.compose.project=gestao-crises"
```

### Verificar recursos usados

```bash
docker stats gestao-crises-backend gestao-crises-postgres
```

---

## 🐛 Troubleshooting

### Backend não conecta ao PostgreSQL

```bash
# Verificar se PostgreSQL está saudável
docker compose ps

# Ver logs do PostgreSQL
docker compose logs postgres

# Testar conexão manualmente
docker exec gestao-crises-postgres \
  pg_isready -U postgres -d gestao_crises
```

### Porta 8080 já em uso

```bash
# Encontrar processo usando porta 8080
lsof -i :8080

# Matar processo (cuidado!)
kill -9 <PID>

# Ou alterar porta em docker-compose.yml
# ports:
#   - "8081:8080"
```

### pgAdmin esqueceu a senha

```bash
# Remover pgAdmin (em dev)
docker compose down gestao-crises-pgadmin
docker volume rm gestao-crises_pgadmin_data

# Reiniciar
docker compose up pgadmin
```

### Reconstruir depois de mudanças

```bash
# Dev
docker compose build --no-cache backend

# Prod
docker compose -f docker-compose.prod.yml build --no-cache backend
```

---

## 📝 Estrutura de Arquivos Docker

```
Gest-o-de-Crises/
├── Dockerfile.dev           # Build para desenvolvimento
├── Dockerfile.prod          # Build multi-stage para produção
├── docker-compose.yml       # Orquestração desenvolvimento
├── docker-compose.prod.yml  # Orquestração produção
├── .dockerignore           # Arquivos ignorados no build
├── .env.example            # Template de variáveis
├── .vscode/
│   └── launch.json        # Configuração debug VS Code
├── pom.xml
├── src/
│   ├── main/java/com/gestaocrises/...
│   └── main/resources/
│       ├── application.properties
│       ├── privateKey.pem
│       └── publicKey.pem
```

---

## 🔄 Pipeline CI/CD (Opcional)

Para GitHub Actions, crie `.github/workflows/docker.yml`:

```yaml
name: Build Docker Image

on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: docker/setup-buildx-action@v2
      - uses: docker/build-push-action@v4
        with:
          context: .
          file: ./Dockerfile.prod
          push: true
          tags: seu-registry/gestao-crises:latest
```

---

## 🎓 Referência Rápida

```bash
# Desenvolvimento
docker compose up --build          # Iniciar
docker compose down                # Parar
docker compose logs -f             # Ver logs
docker compose exec backend bash   # Entrar no container

# Produção
docker compose -f docker-compose.prod.yml up --build -d
docker compose -f docker-compose.prod.yml logs -f backend
docker compose -f docker-compose.prod.yml down
docker exec -it gestao-crises-postgres-prod psql -U postgres -d gestao_crises
```

---

## ✅ Checklist de Deploy

- [ ] Cópia `.env.example` para `.env`
- [ ] Atualizadas credenciais em `.env`
- [ ] Senha PostgreSQL é forte (32+ caracteres)
- [ ] HTTPS/SSL configurado (nginx reverseproxy)
- [ ] Firewalls permitem apenas porta 8080
- [ ] Backups de dados PostgreSQL configurados
- [ ] Logs centralizados (ELK, DataDog, etc)
- [ ] Monitoramento ativo (Prometheus, New Relic)
- [ ] Plano de rollback documentado

---

## 📞 Suporte

Para questões:

1. Verifique logs: `docker compose logs -f`
2. Valide `.env` contra `.env.example`
3. Teste com `docker ps` se todos containers estão rodando
4. Remova containers e volumes problemáticos: `docker compose down -v`

---

**Última atualização:** 2026-06-16  
**Versão Quarkus:** 3.13.3  
**Versão Java:** 21  
**Versão PostgreSQL:** 16-alpine
