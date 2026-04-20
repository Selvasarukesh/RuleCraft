-- V1__init_schema.sql
-- Rule Engine Database Schema
-- flyway:executeInTransaction=false

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table for authentication
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(200),
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Rule groups / namespaces
CREATE TABLE rule_groups (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    project_name VARCHAR(200),
    enabled BOOLEAN DEFAULT TRUE,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Rules table
CREATE TABLE rules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    group_id UUID NOT NULL REFERENCES rule_groups(id) ON DELETE CASCADE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    priority INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    fire_mode VARCHAR(20) DEFAULT 'FIRST_MATCH',
    output_template JSONB,
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Conditions tree (parent_id = NULL means root)
CREATE TABLE conditions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rule_id UUID NOT NULL REFERENCES rules(id) ON DELETE CASCADE,
    parent_id UUID REFERENCES conditions(id) ON DELETE CASCADE,
    condition_type VARCHAR(10) NOT NULL,  -- LEAF, AND, OR, NOT
    field_name VARCHAR(100),
    operator VARCHAR(30),
    field_value VARCHAR(500),
    field_type VARCHAR(20) DEFAULT 'STRING',  -- STRING, NUMBER, BOOLEAN, DATE
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Audit log
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID,
    action VARCHAR(50) NOT NULL,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT NOW(),
    old_value JSONB,
    new_value JSONB,
    ip_address VARCHAR(50),
    details TEXT
);

-- Evaluation log
CREATE TABLE evaluation_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    group_name VARCHAR(100),
    rule_id UUID,
    rule_name VARCHAR(200),
    input_facts JSONB,
    output_result JSONB,
    matched BOOLEAN DEFAULT FALSE,
    evaluation_time_ms BIGINT,
    evaluated_at TIMESTAMP DEFAULT NOW(),
    called_by VARCHAR(200)
);

-- Indexes
CREATE INDEX idx_rules_group_id ON rules(group_id);
CREATE INDEX idx_rules_enabled ON rules(enabled);
CREATE INDEX idx_rules_priority ON rules(priority DESC);
CREATE INDEX idx_conditions_rule_id ON conditions(rule_id);
CREATE INDEX idx_conditions_parent_id ON conditions(parent_id);
CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_evaluation_group ON evaluation_log(group_name);
CREATE INDEX idx_evaluation_date ON evaluation_log(evaluated_at DESC);

-- Default admin user (password: admin123 - bcrypt)
INSERT INTO users (username, password, email, full_name, role)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTTyU9WxKOi', 'admin@ruleengine.com', 'System Administrator', 'ADMIN');

-- Sample rule group
INSERT INTO rule_groups (name, description, project_name, created_by)
VALUES ('sample-pricing', 'Sample pricing rules for demo', 'E-Commerce Demo', 'admin');
