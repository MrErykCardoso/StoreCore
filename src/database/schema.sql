-- STORECORE - MVP Pessoas (Customer + Collaborator)

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- CUSTOMER
CREATE TABLE IF NOT EXISTS customer (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  cpf TEXT UNIQUE,
  email TEXT,
  phone_number TEXT
  purchase_count INTEGER NOT NULL CHECK(purchase-count > 0)
);

-- COLLABORATOR (CEO / MANAGER / WORKER)
CREATE TABLE IF NOT EXISTS collaborator (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  cpf TEXT NOT NULL UNIQUE,
  email TEXT,
  phone_number TEXT,
  auth TEXT NOT NULL,
  position TEXT NOT NULL,
  hierarchy INT NOT NULL,
  wage NUMERIC(12,2) NOT NULL DEFAULT 0.00,
  role TEXT NOT NULL,
  CONSTRAINT chk_role CHECK (role IN ('CEO', 'MANAGER', 'WORKER'))
);

ALTER TABLE customer
  ADD COLUMN IF NOT EXISTS purchase_count 
  INTEGER NOT NULL DEFAULT 0 CHECK(purchase_count >= 0);

UPDATE TABLE customer
  SET cpf = NULL WHERE btrim(cpf) = '';

-- CUSTOMER ARCHIVED
CREATE TABLE IF NOT EXISTS archived_customer (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL,
  cpf TEXT,
  email TEXT,
  phone_number TEXT,
  purchase_count INTEGER NOT NULL CHECK(purchase_count > 0)
);

-- CUSTOMER ARCHIVED
CREATE TABLE IF NOT EXISTS archived_collaborator (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL,
  cpf TEXT NOT NULL,
  email TEXT,
  phone_number TEXT,
  position TEXT NOT NULL,
  hierarchy INTEGER NOT NULL,
  wage NUMERIC(12,2) NOT NULL,
  role TEXT NOT NULL CHECK(role IN('CEO', 'MANAGER', 'WORKER'))
);
