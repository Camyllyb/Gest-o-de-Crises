# Exemplo de Configuração Nginx para Produção

Use este arquivo como referência para configurar nginx como reverseproxy (altamente recomendado em produção).

## Instalação

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install nginx

# RHEL/CentOS
sudo yum install nginx

# Start
sudo systemctl start nginx
sudo systemctl enable nginx
```

## Configuração Básica

Crie arquivo: `/etc/nginx/sites-available/gestao-crises`

```nginx
upstream backend {
    # Aponta para o Docker na porta 8080
    server localhost:8080;
    keepalive 64;
}

# Redirecionar HTTP → HTTPS
server {
    listen 80;
    server_name seu-dominio.com www.seu-dominio.com;
    
    location /.well-known/acme-challenge/ {
        root /var/www/certbot;
    }
    
    location / {
        return 301 https://$host$request_uri;
    }
}

# HTTPS (depois de instalar certificado SSL)
server {
    listen 443 ssl http2;
    server_name seu-dominio.com www.seu-dominio.com;
    
    # Certificado SSL (Let's Encrypt)
    ssl_certificate /etc/letsencrypt/live/seu-dominio.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/seu-dominio.com/privkey.pem;
    
    # Configurações SSL
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;
    
    # Headers de segurança
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-Frame-Options "DENY" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "no-referrer-when-downgrade" always;
    
    # Gzip compression
    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
    gzip_min_length 1000;
    
    # Rate limiting
    limit_req_zone $binary_remote_addr zone=general:10m rate=100r/m;
    limit_req_zone $binary_remote_addr zone=login:10m rate=10r/m;
    
    # Log
    access_log /var/log/nginx/gestao-crises-access.log;
    error_log /var/log/nginx/gestao-crises-error.log;
    
    client_max_body_size 10M;
    
    # Proxy para o Quarkus
    location / {
        limit_req zone=general burst=20 nodelay;
        
        proxy_pass http://backend;
        proxy_http_version 1.1;
        
        # Headers HTTP
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header Connection "";
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        
        # Buffering
        proxy_buffering on;
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
    }
    
    # Rate limiting específico para login
    location /auth/login {
        limit_req zone=login burst=5 nodelay;
        
        proxy_pass http://backend;
        proxy_http_version 1.1;
        
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header Connection "";
    }
    
    # Health check (não log)
    location /health {
        access_log off;
        proxy_pass http://backend;
    }
    
    # Metrics (privado)
    location /metrics {
        allow 127.0.0.1;
        deny all;
        proxy_pass http://backend;
    }
}
```

## Ativar Configuração

```bash
# Verificar sintaxe
sudo nginx -t

# Criar link simbólico
sudo ln -s /etc/nginx/sites-available/gestao-crises \
          /etc/nginx/sites-enabled/gestao-crises

# Remover default (se existir)
sudo rm /etc/nginx/sites-enabled/default

# Recarregar nginx
sudo systemctl reload nginx
```

## Instalar SSL com Let's Encrypt

```bash
# Instalar certbot
sudo apt install certbot python3-certbot-nginx

# Gerar certificado
sudo certbot --nginx -d seu-dominio.com -d www.seu-dominio.com

# Certificado será instalado automaticamente em:
# /etc/letsencrypt/live/seu-dominio.com/

# Testar renovação automática
sudo certbot renew --dry-run
```

## Monitorar Nginx

```bash
# Ver status
systemctl status nginx

# Ver logs em tempo real
sudo tail -f /var/log/nginx/gestao-crises-access.log
sudo tail -f /var/log/nginx/gestao-crises-error.log

# Testar conectividade
curl -v https://seu-dominio.com
curl -v https://seu-dominio.com/auth/login
```

## Performance Tuning

Edite `/etc/nginx/nginx.conf`:

```nginx
user www-data;
worker_processes auto;  # Automático baseado em CPUs
worker_rlimit_nofile 65535;

events {
    worker_connections 4096;
    use epoll;
}

http {
    upstream backend {
        # Balanceamento (se múltiplos backends)
        server localhost:8080 max_fails=3 fail_timeout=30s;
        # server localhost:8081;  # Segundo backend
        
        keepalive 32;
    }
    
    # ... resto da config
}
```

## Troubleshooting

### Conexão recusada

```bash
# Verificar se Docker está rodando
docker ps | grep gestao-crises-backend

# Verificar porta 8080
netstat -tulpn | grep 8080

# Testar conexão
curl -v http://localhost:8080
```

### Certificado expirado

```bash
# Renovar manualmente
sudo certbot renew --force-renewal

# Ver certificados instalados
sudo certbot certificates
```

### Rate limiting muito restritivo

Ajuste em nginx.conf:

```nginx
limit_req_zone $binary_remote_addr zone=general:10m rate=500r/m;  # Mais permissivo
```

### CORS bloqueado

Verifique `application.properties`:

```properties
quarkus.http.cors=true
quarkus.http.cors.origins=https://seu-dominio.com
```

---

## Comparação: Docker vs Nginx

| Aspecto | Docker (porta 8080) | Nginx Reverseproxy |
|---|---|---|
| Acesso direto | ✅ (inseguro) | ❌ (bloqueado) |
| HTTPS | ❌ | ✅ |
| Rate limiting | ❌ | ✅ |
| Compressão | ❌ | ✅ |
| Cache | ❌ | ✅ |
| Roteamento múltiplo | ❌ | ✅ |
| Segurança | Baixa | Alta |

**Recomendação:** Use sempre Nginx em produção! 🔒

---

## Exemplo Completo (Copiar e Colar)

```bash
# 1. Criar arquivo
sudo cat > /etc/nginx/sites-available/gestao-crises << 'EOF'
upstream backend {
    server localhost:8080;
    keepalive 64;
}

server {
    listen 80;
    server_name seu-dominio.com;
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl http2;
    server_name seu-dominio.com;
    
    ssl_certificate /etc/letsencrypt/live/seu-dominio.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/seu-dominio.com/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
    
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Content-Type-Options "nosniff" always;
    
    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF

# 2. Ativar
sudo ln -s /etc/nginx/sites-available/gestao-crises /etc/nginx/sites-enabled/

# 3. Testar
sudo nginx -t

# 4. Recarregar
sudo systemctl reload nginx

# 5. Certificado SSL
sudo certbot --nginx -d seu-dominio.com
```

---

**Última atualização:** 2026-06-16
