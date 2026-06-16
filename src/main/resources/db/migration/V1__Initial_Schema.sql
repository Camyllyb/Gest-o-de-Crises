-- Flyway Migration V1__Initial_Schema.sql
-- Criada em: 2026-06-16
-- Descrição: Schema inicial do Sistema de Gestão de Crises

-- Tabela de Perfis
CREATE TABLE IF NOT EXISTS perfil (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Permissões por Perfil
CREATE TABLE IF NOT EXISTS perfil_permissoes (
    perfil_id INTEGER NOT NULL REFERENCES perfil(id) ON DELETE CASCADE,
    permissao VARCHAR(50) NOT NULL,
    PRIMARY KEY (perfil_id, permissao)
);

-- Tabela de Usuários
CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    perfil_id INTEGER NOT NULL REFERENCES perfil(id),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Crises
CREATE TABLE IF NOT EXISTS crise (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT NOT NULL,
    localizacao VARCHAR(255) NOT NULL,
    gravidade VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    criado_por_id INTEGER NOT NULL REFERENCES usuario(id),
    responsavel_id INTEGER REFERENCES usuario(id),
    criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizada_em TIMESTAMP,
    encerrada_em TIMESTAMP
);

-- Tabela de Atualizações de Crises
CREATE TABLE IF NOT EXISTS atualizacao_crise (
    id SERIAL PRIMARY KEY,
    crise_id INTEGER NOT NULL REFERENCES crise(id) ON DELETE CASCADE,
    usuario_id INTEGER NOT NULL REFERENCES usuario(id),
    descricao TEXT NOT NULL,
    novo_status VARCHAR(20) NOT NULL,
    criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Auditoria
CREATE TABLE IF NOT EXISTS auditoria (
    id SERIAL PRIMARY KEY,
    acao VARCHAR(255) NOT NULL,
    recurso VARCHAR(100) NOT NULL,
    metodo_http VARCHAR(10) NOT NULL,
    caminho VARCHAR(255) NOT NULL,
    email_usuario VARCHAR(255),
    executada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices para melhor performance
CREATE INDEX IF NOT EXISTS idx_usuario_email ON usuario(email);
CREATE INDEX IF NOT EXISTS idx_usuario_perfil_id ON usuario(perfil_id);
CREATE INDEX IF NOT EXISTS idx_crise_status ON crise(status);
CREATE INDEX IF NOT EXISTS idx_crise_gravidade ON crise(gravidade);
CREATE INDEX IF NOT EXISTS idx_crise_criado_por ON crise(criado_por_id);
CREATE INDEX IF NOT EXISTS idx_crise_responsavel ON crise(responsavel_id);
CREATE INDEX IF NOT EXISTS idx_atualizacao_crise_id ON atualizacao_crise(crise_id);
CREATE INDEX IF NOT EXISTS idx_auditoria_email ON auditoria(email_usuario);
CREATE INDEX IF NOT EXISTS idx_auditoria_executada_em ON auditoria(executada_em);

-- Inserir perfis padrão
INSERT INTO perfil (nome) VALUES ('ADMIN'), ('OPERADOR'), ('VISUALIZADOR')
ON CONFLICT (nome) DO NOTHING;

-- Inserir permissões para ADMIN (todas)
DELETE FROM perfil_permissoes WHERE perfil_id = (SELECT id FROM perfil WHERE nome = 'ADMIN');
INSERT INTO perfil_permissoes (perfil_id, permissao)
SELECT (SELECT id FROM perfil WHERE nome = 'ADMIN'), permissao
FROM (
    VALUES 
    ('USUARIO_CRIAR'),
    ('USUARIO_LISTAR'),
    ('PERFIL_GERENCIAR'),
    ('CRISE_CRIAR'),
    ('CRISE_LISTAR'),
    ('CRISE_ATUALIZAR'),
    ('CRISE_ENCERRAR'),
    ('AUDITORIA_LISTAR')
) AS p(permissao);

-- Inserir permissões para OPERADOR
DELETE FROM perfil_permissoes WHERE perfil_id = (SELECT id FROM perfil WHERE nome = 'OPERADOR');
INSERT INTO perfil_permissoes (perfil_id, permissao)
SELECT (SELECT id FROM perfil WHERE nome = 'OPERADOR'), permissao
FROM (
    VALUES 
    ('CRISE_CRIAR'),
    ('CRISE_LISTAR'),
    ('CRISE_ATUALIZAR')
) AS p(permissao);

-- Inserir permissões para VISUALIZADOR
DELETE FROM perfil_permissoes WHERE perfil_id = (SELECT id FROM perfil WHERE nome = 'VISUALIZADOR');
INSERT INTO perfil_permissoes (perfil_id, permissao)
SELECT (SELECT id FROM perfil WHERE nome = 'VISUALIZADOR'), permissao
FROM (
    VALUES 
    ('CRISE_LISTAR')
) AS p(permissao);
