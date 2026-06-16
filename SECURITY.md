# Guia de Segurança - Sistema de Gestão de Crises

## 🔐 Segurança em Desenvolvimento vs Produção

### Desenvolvimento ✅

```bash
# Chaves JWT (públicas, apenas para dev)
- privateKey.pem
- publicKey.pem

# Credenciais padrão
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres  # OK em dev local

# Debug remoto
JAVA_TOOL_OPTIONS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=0.0.0.0:5005
```

**Segurança:** Baixa, pois é isolado localmente.

---

### Produção ❌ → ✅

```bash
# Chaves JWT (GERAR NOVAS para cada ambiente)
privateKey.pem  # NUNCA commitar
publicKey.pem   # NUNCA commitar

# Credenciais fortes
POSTGRES_PASSWORD=64-caracteres-aleatorios-e-complexos

# Sem debug
# (não exponha porta 5005)

# HTTPS/SSL
# nginx reverseproxy com Let's Encrypt
```

**Segurança:** Alta, com isolamento de rede e autenticação.

---

## 🔑 Gerar Chaves JWT Seguras

### Para Desenvolvimento (OK compartilhar)

Já estão em `src/main/resources/` com 2048 bits.

Verificar:

```bash
openssl rsa -in src/main/resources/privateKey.pem -text -noout | head -20
```

### Para Produção (NUNCA compartilhar)

1. **Gerar novo par RSA (4096 bits para produção):**

```bash
# Gerar chave privada
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:4096 \
  -out privateKey.pem

# Gerar chave pública
openssl rsa -pubout -in privateKey.pem -out publicKey.pem
```

2. **Armazenar seguro:**

```bash
# NÃO commitar no Git
# Armazenar em:
# - AWS Secrets Manager
# - HashiCorp Vault
# - Azure Key Vault
# - GitHub Secrets
```

3. **Usar em Docker:**

```bash
# Opção 1: Copiar para container em build time
COPY privateKey.pem src/main/resources/

# Opção 2: Injetar como variável de ambiente (melhor)
docker run -e QUARKUS_SMALLRYE_JWT_SIGN_KEY_LOCATION=/secrets/privateKey.pem
```

---

## 🛡️ Segurança de Banco de Dados

### Desenvolvimento

```yaml
# docker-compose.yml
postgres:
  environment:
    POSTGRES_PASSWORD: postgres  # OK em dev local
  ports:
    - "5432:5432"  # Exposto para acesso local
```

### Produção

```yaml
# docker-compose.prod.yml
postgres:
  environment:
    POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}  # Variável de ambiente
  # NÃO EXPOR PORTA 5432!
  networks:
    - gestao-crises-prod-network  # Rede isolada
```

**Acesso seguro em produção:**

```bash
# Opção 1: Docker Exec (melhor)
docker exec -it gestao-crises-postgres-prod \
  psql -U postgres -d gestao_crises

# Opção 2: Túnel SSH
ssh -L 5432:localhost:5432 seu-usuario@seu-servidor

# Opção 3: pgAdmin com autenticação (temporário)
# Configure PGADMIN_CONFIG_ENHANCED_COOKIE_PROTECTION=true
```

---

## 🔒 Variáveis de Ambiente em Produção

### Criar .env seguro

```bash
# 1. Copiar template
cp .env.example .env

# 2. Gerar senhas aleatórias
openssl rand -base64 32  # PostgreSQL
openssl rand -base64 32  # pgAdmin (se usar)

# 3. Preencher .env
cat > .env << 'EOF'
POSTGRES_DB=gestao_crises
POSTGRES_USER=postgres
POSTGRES_PASSWORD=YOUR_RANDOM_32_CHAR_PASSWORD_HERE
EOF

# 4. Restringir permissões
chmod 600 .env

# 5. NÃO commitar
echo ".env" >> .gitignore
git add .gitignore
git commit -m "Protect .env from being committed"
```

### Armazenar em CI/CD

**GitHub Actions:**

```yaml
# .github/workflows/deploy.yml
env:
  POSTGRES_PASSWORD: ${{ secrets.POSTGRES_PASSWORD }}
  QUARKUS_DATASOURCE_PASSWORD: ${{ secrets.POSTGRES_PASSWORD }}
```

Configure em **Settings → Secrets and variables → Actions**

---

## 🚀 Hardening em Produção

### 1. Firewall (UFW no Ubuntu)

```bash
# Permitir apenas SSH, HTTP, HTTPS
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp   # SSH
sudo ufw allow 80/tcp   # HTTP
sudo ufw allow 443/tcp  # HTTPS
sudo ufw enable
```

**NÃO ABRIR:**
- ❌ 5432 (PostgreSQL)
- ❌ 5005 (Debug)
- ❌ 5050 (pgAdmin)
- ❌ 8080 (direto, usar nginx)

### 2. HTTPS com Let's Encrypt

Use nginx reverseproxy:

```nginx
# /etc/nginx/sites-available/gestao-crises
server {
    listen 80;
    server_name seu-dominio.com;
    
    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

Instalar SSL:

```bash
sudo apt update && sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d seu-dominio.com
```

### 3. Limitar Taxa (Rate Limiting)

```nginx
limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;

location /auth/login {
    limit_req zone=api burst=5 nodelay;
    proxy_pass http://localhost:8080;
}
```

### 4. Headers de Segurança

```nginx
add_header X-Content-Type-Options "nosniff";
add_header X-Frame-Options "DENY";
add_header X-XSS-Protection "1; mode=block";
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains";
```

### 5. CORS em Produção

Edite `application.properties`:

```properties
quarkus.http.cors=true
quarkus.http.cors.origins=https://seu-frontend.com
quarkus.http.cors.methods=GET,POST,PUT,DELETE,OPTIONS
quarkus.http.cors.headers=Content-Type,Authorization
quarkus.http.cors.access-control-max-age=24h
```

---

## 🔍 Auditar Segurança

### Verificar configurações Docker

```bash
# Verificar se PostgreSQL está exposto
docker port gestao-crises-postgres-prod

# Verificar variáveis de ambiente (NÃO fará)
docker inspect gestao-crises-backend-prod | grep Env

# Verificar volumes
docker volume inspect gestao-crises_postgres_prod_data
```

### Logs e Monitoramento

```bash
# Ver erros de autenticação
docker compose logs backend | grep -i "unauthorized\|403\|401"

# Ver tentativas de SQL injection (logs do PostgreSQL)
docker exec -it gestao-crises-postgres-prod \
  psql -U postgres -c "SELECT * FROM pg_stat_statements WHERE query LIKE '%DROP%';"
```

### Penetration Testing (Básico)

```bash
# Testar CORS
curl -H "Origin: https://attacker.com" \
  -H "Access-Control-Request-Method: POST" \
  -X OPTIONS http://localhost:8080 -v

# Testar rate limiting
for i in {1..20}; do
  curl -s http://localhost:8080/auth/login &
done
wait

# Testar SQL injection
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@email.com\"; DROP TABLE usuario; --","senha":"test"}'
```

---

## 🔄 Rotação de Segredos

### Trocar Senha PostgreSQL

```bash
# 1. Conectar como admin
docker exec -it gestao-crises-postgres-prod \
  psql -U postgres -d postgres

# 2. Mudar senha
ALTER USER postgres WITH PASSWORD 'nova-senha-segura';

# 3. Atualizar .env
POSTGRES_PASSWORD=nova-senha-segura

# 4. Reiniciar (OU editar arquivo ambiente)
docker compose -f docker-compose.prod.yml restart backend
```

### Renovar Certificado SSL

```bash
# Let's Encrypt renova automaticamente (cron)
sudo certbot renew --dry-run  # Testar
sudo certbot renew             # Renovar
```

### Gerar Novas Chaves JWT

```bash
# 1. Gerar novo par
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:4096 \
  -out privateKey.pem.new
openssl rsa -pubout -in privateKey.pem.new -out publicKey.pem.new

# 2. Testar em staging
# 3. Fazer backup da chave antiga
mv src/main/resources/privateKey.pem src/main/resources/privateKey.pem.bak

# 4. Usar nova chave
mv privateKey.pem.new src/main/resources/privateKey.pem
mv publicKey.pem.new src/main/resources/publicKey.pem

# 5. Redeploy
docker compose -f docker-compose.prod.yml up --build -d
```

**Nota:** Tokens antigas deixarão de funcionar. Usuários precisarão fazer login novamente.

---

## 📋 Checklist de Segurança

### Antes de Deploy

- [ ] .env criado e gitignored
- [ ] Senhas PostgreSQL geradas com `openssl rand -base64 32`
- [ ] Chaves JWT de produção geradas (4096 bits)
- [ ] Email admin alterado (pgAdmin)
- [ ] Firewall configurado (não expõe 5432, 5005, 5050)
- [ ] HTTPS com Let's Encrypt ativo
- [ ] CORS configurado para domínio legítimo
- [ ] Rate limiting ativo
- [ ] Headers de segurança adicionados (nginx)
- [ ] Logs centralizados (ELK, DataDog)
- [ ] Monitoramento de intrusão (Fail2ban)
- [ ] Backup automático PostgreSQL

### Em Execução

- [ ] Verificar logs regularmente
- [ ] Atualizar OS e dependências mensalmente
- [ ] Rotar senhas a cada 90 dias
- [ ] Renovar certificado SSL (automático)
- [ ] Testar disaster recovery (backup → restore)
- [ ] Monitorar CPU, memória, disco
- [ ] Auditar accessos a banco (pgAdmin apenas temporário)

---

## 📚 Referências

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [PostgreSQL Security](https://www.postgresql.org/docs/current/sql-syntax.html)
- [Quarkus Security Guide](https://quarkus.io/guides/security-overview)
- [Docker Security Best Practices](https://docs.docker.com/engine/security/)
- [Let's Encrypt](https://letsencrypt.org/)

---

**Último review:** 2026-06-16  
**Próxima revisão recomendada:** 2026-09-16
