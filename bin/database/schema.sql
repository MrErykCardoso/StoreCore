-- STORECORE - MVP Pessoas

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Clientes ativos
CREATE TABLE IF NOT EXISTS customer (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    cpf TEXT UNIQUE,
    email TEXT,
    phone_number TEXT
);

-- Funciona tanto para uma tabela nova quanto para a versão anterior.
ALTER TABLE customer
    ADD COLUMN IF NOT EXISTS purchase_count INTEGER NOT NULL DEFAULT 0;

-- Corrige também a coluna caso ela já exista sem valor padrão.
ALTER TABLE customer
    ALTER COLUMN purchase_count SET DEFAULT 0;

-- Substitui o CHECK antigo, que exigia pelo menos uma compra.
ALTER TABLE customer
    DROP CONSTRAINT IF EXISTS customer_purchase_count_check;

ALTER TABLE customer
    ADD CONSTRAINT customer_purchase_count_check
    CHECK (purchase_count >= 0);

-- Normaliza CPFs opcionais que já foram gravados em branco.
UPDATE customer
SET cpf = NULL
WHERE btrim(cpf) = '';

-- Colaboradores ativos
CREATE TABLE IF NOT EXISTS collaborator (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    cpf TEXT NOT NULL UNIQUE,
    email TEXT,
    phone_number TEXT,
    auth TEXT NOT NULL,
    position TEXT NOT NULL,
    hierarchy INTEGER NOT NULL,
    wage NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    role TEXT NOT NULL,
    CONSTRAINT chk_role CHECK (role IN ('CEO', 'MANAGER', 'WORKER'))
);

-- Clientes arquivados: somente quem tem histórico de compra ou serviço.
CREATE TABLE IF NOT EXISTS archived_customer (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    cpf TEXT,
    email TEXT,
    phone_number TEXT,
    purchase_count INTEGER NOT NULL CHECK (purchase_count > 0)
);

-- Colaboradores arquivados
CREATE TABLE IF NOT EXISTS archived_collaborator (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    cpf TEXT NOT NULL,
    email TEXT,
    phone_number TEXT,
    position TEXT NOT NULL,
    hierarchy INTEGER NOT NULL,
    wage NUMERIC(12,2) NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('CEO', 'MANAGER', 'WORKER'))
);