-- AI Employee Collaboration System - Database Schema
-- Version: 1.0
-- Date: 2026-02-16

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgvector";

-- Enable vector support
CREATE EXTENSION IF NOT EXISTS vector;

-- ======================================================================
-- 1. PROJECTS TABLE
-- ======================================================================
CREATE TABLE projects (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(200) NOT NULL,
    code            VARCHAR(50),
    customer_id     UUID REFERENCES customers(id),
    status          VARCHAR(20) NOT NULL DEFAULT 'lead',
    stage           VARCHAR(50),
    estimated_value DECIMAL(15,2),
    contract_value  DECIMAL(15,2),
    bid_deadline    TIMESTAMP,
    contract_date   DATE,
    description     TEXT,
    requirements    JSONB,
    tech_stack      JSONB,
    risk_assessment JSONB,
    tags            JSONB DEFAULT '[]',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),

    CONSTRAINT chk_projects_status CHECK (status IN ('lead', 'opportunity', 'execution', 'completed', 'cancelled'))
);

-- Indexes for projects table
CREATE INDEX idx_projects_customer ON projects(customer_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_deadline ON projects(bid_deadline);
CREATE INDEX idx_projects_created ON projects(created_at DESC);

-- ======================================================================
-- 2. CUSTOMERS TABLE
-- ======================================================================
CREATE TABLE customers (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name               VARCHAR(200) NOT NULL,
    short_name         VARCHAR(100),
    type               VARCHAR(20) NOT NULL,
    industry           VARCHAR(100),
    region             VARCHAR(100),
    address            VARCHAR(500),
    level              VARCHAR(20) DEFAULT 'normal',
    org_structure      JSONB,
    relationship_score INTEGER DEFAULT 50,
    tags               JSONB DEFAULT '[]',
    notes              TEXT,
    website            VARCHAR(500),
    last_contact_at    TIMESTAMP,
    next_follow_up_at  TIMESTAMP,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_customers_type CHECK (type IN ('government', 'enterprise', 'other')),
    CONSTRAINT chk_customers_level CHECK (level IN ('key', 'normal', 'potential'))
);

-- Indexes for customers table
CREATE INDEX idx_customers_type ON customers(type);
CREATE INDEX idx_customers_region ON customers(region);
CREATE INDEX idx_customers_level ON customers(level);
CREATE INDEX idx_customers_follow_up ON customers(next_follow_up_at);

-- ======================================================================
-- 3. CONTACTS TABLE
-- ======================================================================
CREATE TABLE contacts (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id  UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    name         VARCHAR(100) NOT NULL,
    title        VARCHAR(100),
    department   VARCHAR(100),
    role         VARCHAR(50),
    importance   VARCHAR(20) DEFAULT 'normal',
    phone        VARCHAR(50),
    mobile       VARCHAR(50),
    email        VARCHAR(200),
    wechat       VARCHAR(100),
    birthday     DATE,
    preferences  JSONB,
    notes        TEXT,
    is_active    BOOLEAN DEFAULT TRUE,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_contacts_role CHECK (role IN ('decision_maker', 'influencer', 'user', 'champion')),
    CONSTRAINT chk_contacts_importance CHECK (importance IN ('key', 'normal', 'low'))
);

-- Indexes for contacts table
CREATE INDEX idx_contacts_customer ON contacts(customer_id);
CREATE INDEX idx_contacts_role ON contacts(role);

-- ======================================================================
-- 4. INTERACTIONS TABLE
-- ======================================================================
CREATE TABLE interactions (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id    UUID NOT NULL REFERENCES customers(id),
    project_id     UUID REFERENCES projects(id),
    contact_ids    JSONB DEFAULT '[]',
    type           VARCHAR(30) NOT NULL,
    subject        VARCHAR(300),
    content        TEXT,
    summary        TEXT,
    key_points     JSONB,
    sentiment      VARCHAR(20),
    next_actions   JSONB,
    next_action_at TIMESTAMP,
    interaction_at TIMESTAMP NOT NULL,
    duration       INTEGER,
    location       VARCHAR(200),
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_interactions_type CHECK (type IN ('call', 'meeting', 'email', 'wechat', 'visit', 'other'))
);

-- Indexes for interactions table
CREATE INDEX idx_interactions_customer ON interactions(customer_id);
CREATE INDEX idx_interactions_project ON interactions(project_id);
CREATE INDEX idx_interactions_time ON interactions(interaction_at DESC);
CREATE INDEX idx_interactions_next_action ON interactions(next_action_at) WHERE next_action_at IS NOT NULL;

-- ======================================================================
-- 5. DOCUMENTS TABLE
-- ======================================================================
CREATE TABLE documents (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id      UUID REFERENCES projects(id),
    customer_id     UUID REFERENCES customers(id),
    name            VARCHAR(300) NOT NULL,
    original_name   VARCHAR(300),
    type            VARCHAR(50) NOT NULL,
    file_path       VARCHAR(1000) NOT NULL,
    file_size       BIGINT,
    file_ext        VARCHAR(20),
    mime_type       VARCHAR(100),
    content_text    TEXT,
    ai_analysis     JSONB,
    ai_summary      TEXT,
    embedding       vector(1536),
    version         INTEGER DEFAULT 1,
    is_latest       BOOLEAN DEFAULT TRUE,
    parent_id       UUID REFERENCES documents(id),
    tags            JSONB DEFAULT '[]',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_documents_type CHECK (type IN ('bid', 'solution', 'report', 'contract', 'policy', 'other'))
);

-- Indexes for documents table
CREATE INDEX idx_documents_project ON documents(project_id);
CREATE INDEX idx_documents_customer ON documents(customer_id);
CREATE INDEX idx_documents_type ON documents(type);
CREATE INDEX idx_documents_latest ON documents(is_latest) WHERE is_latest = TRUE;
CREATE INDEX idx_documents_embedding ON documents USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- ======================================================================
-- 6. KNOWLEDGE TABLE
-- ======================================================================
CREATE TABLE knowledge (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title          VARCHAR(300) NOT NULL,
    content        TEXT NOT NULL,
    summary        TEXT,
    category       VARCHAR(50) NOT NULL,
    subcategory    VARCHAR(50),
    tags           JSONB DEFAULT '[]',
    keywords       JSONB DEFAULT '[]',
    embedding      vector(1536),
    source_type    VARCHAR(30),
    source_id      UUID,
    source_name    VARCHAR(200),
    author         VARCHAR(100),
    effective_date DATE,
    expire_date    DATE,
    view_count     INTEGER DEFAULT 0,
    use_count      INTEGER DEFAULT 0,
    rating         DECIMAL(2,1),
    is_verified    BOOLEAN DEFAULT FALSE,
    is_featured    BOOLEAN DEFAULT FALSE,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_knowledge_category CHECK (category IN ('industry', 'solution', 'case', 'sales', 'lesson', 'template', 'other'))
);

-- Indexes for knowledge table
CREATE INDEX idx_knowledge_category ON knowledge(category);
CREATE INDEX idx_knowledge_source ON knowledge(source_type, source_id);
CREATE INDEX idx_knowledge_tags ON knowledge USING GIN (tags);
CREATE INDEX idx_knowledge_embedding ON knowledge USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- ======================================================================
-- 7. KNOWLEDGE_RELATIONS TABLE
-- ======================================================================
CREATE TABLE knowledge_relations (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    knowledge_id     UUID NOT NULL REFERENCES knowledge(id) ON DELETE CASCADE,
    related_id       UUID NOT NULL REFERENCES knowledge(id) ON DELETE CASCADE,
    relation_type    VARCHAR(30) NOT NULL,
    score            DECIMAL(3,2),
    created_at       TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_knowledge_relations_type CHECK (relation_type IN ('similar', 'parent', 'child', 'related')),
    CONSTRAINT uk_knowledge_relation UNIQUE (knowledge_id, related_id)
);

-- ======================================================================
-- 8. AI_SESSIONS TABLE
-- ======================================================================
CREATE TABLE ai_sessions (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agent_type     VARCHAR(30) NOT NULL,
    title          VARCHAR(200),
    project_id     UUID REFERENCES projects(id),
    customer_id    UUID REFERENCES customers(id),
    document_id    UUID REFERENCES documents(id),
    context        JSONB,
    summary        TEXT,
    message_count  INTEGER DEFAULT 0,
    status         VARCHAR(20) DEFAULT 'active',
    last_message_at TIMESTAMP,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_ai_sessions_agent CHECK (agent_type IN ('intel', 'doc', 'crm', 'knowledge'))
);

-- Indexes for ai_sessions table
CREATE INDEX idx_ai_sessions_agent ON ai_sessions(agent_type);
CREATE INDEX idx_ai_sessions_project ON ai_sessions(project_id);
CREATE INDEX idx_ai_sessions_status ON ai_sessions(status);
CREATE INDEX idx_ai_sessions_last_message ON ai_sessions(last_message_at DESC);

-- ======================================================================
-- 9. AI_MESSAGES TABLE
-- ======================================================================
CREATE TABLE ai_messages (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID NOT NULL REFERENCES ai_sessions(id) ON DELETE CASCADE,
    role            VARCHAR(20) NOT NULL,
    content         TEXT NOT NULL,
    tool_name       VARCHAR(100),
    tool_input      JSONB,
    tool_output     JSONB,
    model           VARCHAR(50),
    tokens_input    INTEGER,
    tokens_output   INTEGER,
    latency_ms      INTEGER,
    feedback        VARCHAR(20),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_ai_messages_role CHECK (role IN ('user', 'assistant', 'system', 'tool'))
);

-- Indexes for ai_messages table
CREATE INDEX idx_ai_messages_session ON ai_messages(session_id);
CREATE INDEX idx_ai_messages_created ON ai_messages(created_at);

-- ======================================================================
-- 10. REMINDERS TABLE
-- ======================================================================
CREATE TABLE reminders (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title          VARCHAR(200) NOT NULL,
    description    TEXT,
    type           VARCHAR(30) NOT NULL,
    project_id     UUID REFERENCES projects(id),
    customer_id    UUID REFERENCES customers(id),
    interaction_id UUID REFERENCES interactions(id),
    remind_at      TIMESTAMP NOT NULL,
    repeat_type    VARCHAR(20) DEFAULT 'none',
    repeat_config  JSONB,
    priority       VARCHAR(20) DEFAULT 'normal',
    status         VARCHAR(20) DEFAULT 'pending',
    snoozed_until  TIMESTAMP,
    notification_channels JSONB DEFAULT '["desktop"]',
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_reminders_type CHECK (type IN ('follow_up', 'deadline', 'payment', 'meeting', 'custom')),
    CONSTRAINT chk_reminders_status CHECK (status IN ('pending', 'done', 'dismissed', 'snoozed'))
);

-- Indexes for reminders table
CREATE INDEX idx_reminders_time ON reminders(remind_at);
CREATE INDEX idx_reminders_status ON reminders(status);
CREATE INDEX idx_reminders_project ON reminders(project_id);

-- ======================================================================
-- 11. BIDDING_SOURCES TABLE
-- ======================================================================
CREATE TABLE bidding_sources (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(200) NOT NULL,
    url             VARCHAR(500),
    type            VARCHAR(20) NOT NULL,
    region          VARCHAR(100),
    is_active       BOOLEAN DEFAULT TRUE,
    crawl_config    JSONB,
    last_crawl_at   TIMESTAMP,
    crawl_interval  INTEGER DEFAULT 3600,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ======================================================================
-- 12. BIDDING_ITEMS TABLE
-- ======================================================================
CREATE TABLE bidding_items (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id       UUID NOT NULL REFERENCES bidding_sources(id),
    title           VARCHAR(500) NOT NULL,
    project_name    VARCHAR(500),
    purchaser       VARCHAR(300),
    agency          VARCHAR(300),
    budget          DECIMAL(15,2),
    bid_type        VARCHAR(50),
    publish_date    DATE,
    deadline        TIMESTAMP,
    region          VARCHAR(100),
    industry        VARCHAR(100),
    url             VARCHAR(1000),
    content         TEXT,
    ai_analysis     JSONB,
    is_matched      BOOLEAN DEFAULT FALSE,
    is_read         BOOLEAN DEFAULT FALSE,
    project_id      UUID REFERENCES projects(id),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indexes for bidding_items table
CREATE INDEX idx_bidding_source ON bidding_items(source_id);
CREATE INDEX idx_bidding_deadline ON bidding_items(deadline);
CREATE INDEX idx_bidding_matched ON bidding_items(is_matched) WHERE is_matched = TRUE;

-- ======================================================================
-- 13. SYSTEM_CONFIG TABLE
-- ======================================================================
CREATE TABLE system_config (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category    VARCHAR(50) NOT NULL,
    key         VARCHAR(100) NOT NULL,
    value       TEXT,
    value_type  VARCHAR(20) DEFAULT 'string',
    is_encrypted BOOLEAN DEFAULT FALSE,
    description TEXT,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_system_config UNIQUE (category, key)
);

-- ======================================================================
-- 14. OPERATION_LOGS TABLE
-- ======================================================================
CREATE TABLE operation_logs (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    module       VARCHAR(50) NOT NULL,
    action       VARCHAR(50) NOT NULL,
    entity_type  VARCHAR(50),
    entity_id    UUID,
    old_value    JSONB,
    new_value    JSONB,
    description  TEXT,
    ip_address   VARCHAR(50),
    user_agent   VARCHAR(500),
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indexes for operation_logs table
CREATE INDEX idx_operation_logs_module ON operation_logs(module);
CREATE INDEX idx_operation_logs_entity ON operation_logs(entity_type, entity_id);
CREATE INDEX idx_operation_logs_time ON operation_logs(created_at DESC);

-- ======================================================================
-- VIEWS FOR COMMON QUERIES
-- ======================================================================

-- View: Upcoming projects with deadlines
CREATE VIEW v_upcoming_projects AS
SELECT p.id, p.name, p.status, p.estimated_value, p.bid_deadline,
       c.name AS customer_name,
       EXTRACT(DAY FROM (p.bid_deadline - NOW())) AS days_until_deadline
FROM projects p
LEFT JOIN customers c ON p.customer_id = c.id
WHERE p.status IN ('lead', 'opportunity', 'execution')
ORDER BY p.bid_deadline ASC;

-- View: Follow-up tasks for today
CREATE VIEW v_today_reminders AS
SELECT r.id, r.title, r.type, r.project_id, r.customer_id,
       p.name AS project_name, c.name AS customer_name,
       r.remind_at, r.priority, r.status
FROM reminders r
LEFT JOIN projects p ON r.project_id = p.id
LEFT JOIN customers c ON r.customer_id = c.id
WHERE r.remind_at::date = CURRENT_DATE AND r.status = 'pending';

-- View: Customer interaction statistics
CREATE VIEW v_customer_stats AS
SELECT c.id, c.name, c.type, c.level,
       COUNT(i.id) AS interaction_count,
       COUNT(DISTINCT c2.id) AS contact_count,
       COUNT(DISTINCT p.id) AS project_count,
       AVG(i.duration) AS avg_interaction_duration
FROM customers c
LEFT JOIN interactions i ON c.id = i.customer_id
LEFT JOIN contacts c2 ON c.id = c2.customer_id
LEFT JOIN projects p ON c.id = p.customer_id
GROUP BY c.id, c.name, c.type, c.level;

-- ======================================================================
-- TRIGGERS FOR AUTOMATIC UPDATES
-- ======================================================================

-- Trigger to update updated_at timestamp for projects
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_projects_updated_at BEFORE UPDATE ON projects
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_customers_updated_at BEFORE UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_contacts_updated_at BEFORE UPDATE ON contacts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_documents_updated_at BEFORE UPDATE ON documents
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_knowledge_updated_at BEFORE UPDATE ON knowledge
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ai_sessions_updated_at BEFORE UPDATE ON ai_sessions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ai_messages_created_at BEFORE INSERT ON ai_messages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reminders_updated_at BEFORE UPDATE ON reminders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_system_config_updated_at BEFORE UPDATE ON system_config
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_operation_logs_created_at BEFORE INSERT ON operation_logs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
