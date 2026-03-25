-- IMS Database Schema
-- PostgreSQL DDL for Incident Management System

-- =====================================================
-- EMPLOYEES TABLE
-- =====================================================
CREATE TABLE ims_employees (
    employee_id BIGINT PRIMARY KEY,
    name VARCHAR NOT NULL,
    email VARCHAR NOT NULL UNIQUE,
    role VARCHAR NOT NULL
);

-- =====================================================
-- EMPLOYEE AUTHENTICATION TABLE
-- =====================================================
CREATE TABLE ims_employee_auth (
    employee_id BIGINT PRIMARY KEY REFERENCES ims_employees(employee_id),
    password VARCHAR NOT NULL,
    active BOOLEAN NOT NULL
);

-- =====================================================
-- CATEGORIES TABLE
-- =====================================================
CREATE TABLE ims_category (
    category_id BIGINT PRIMARY KEY,
    category_name VARCHAR NOT NULL UNIQUE
);

-- =====================================================
-- SLA (SERVICE LEVEL AGREEMENT) TABLE
-- =====================================================
CREATE TABLE ims_sla (
    sla_id BIGINT PRIMARY KEY,
    priority VARCHAR NOT NULL,
    resolution_time_hours INTEGER NOT NULL
);

-- =====================================================
-- INCIDENT TICKETS TABLE
-- =====================================================
CREATE TABLE ims_incident_ticket (
    ticket_id BIGINT PRIMARY KEY,
    title VARCHAR NOT NULL,
    priority VARCHAR NOT NULL,
    status VARCHAR NOT NULL,
    approved BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    closed_at TIMESTAMP,
    created_by BIGINT NOT NULL REFERENCES ims_employees(employee_id),
    assigned_to BIGINT REFERENCES ims_employees(employee_id),
    closed_by BIGINT REFERENCES ims_employees(employee_id),
    category_id BIGINT NOT NULL REFERENCES ims_category(category_id),
    sla_id BIGINT NOT NULL REFERENCES ims_sla(sla_id)
);

-- =====================================================
-- TICKET ASSIGNMENTS TABLE
-- =====================================================
CREATE TABLE ims_ticket_assignment (
    assignment_id BIGINT PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES ims_incident_ticket(ticket_id),
    employee_id BIGINT NOT NULL REFERENCES ims_employees(employee_id),
    assigned_at TIMESTAMP NOT NULL,
    comment VARCHAR
);

-- =====================================================
-- TICKET ASSIGNMENT AUDIT TABLE
-- =====================================================
CREATE TABLE ticket_assignment_audit (
    audit_id BIGINT PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES ims_incident_ticket(ticket_id),
    assigned_by BIGINT NOT NULL REFERENCES ims_employees(employee_id),
    assigned_to BIGINT NOT NULL REFERENCES ims_employees(employee_id),
    assigned_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    closed_at TIMESTAMP
);

-- =====================================================
-- ATTACHMENTS TABLE
-- =====================================================
CREATE TABLE ims_attachment (
    attachment_id BIGINT PRIMARY KEY,
    file_name VARCHAR NOT NULL,
    file_path VARCHAR NOT NULL,
    file_type VARCHAR,
    uploaded_at TIMESTAMP NOT NULL,
    ticket_id BIGINT NOT NULL REFERENCES ims_incident_ticket(ticket_id),
    uploaded_by BIGINT NOT NULL REFERENCES ims_employees(employee_id)
);

-- =====================================================
-- AUTH TOKENS TABLE
-- =====================================================
CREATE TABLE ims_auth_token (
    id BIGINT PRIMARY KEY,
    token VARCHAR NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES ims_employees(employee_id),
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    is_expired BOOLEAN NOT NULL,
    is_revoked BOOLEAN NOT NULL
);

-- =====================================================
-- INDEXES
-- =====================================================
CREATE INDEX idx_incident_ticket_status ON ims_incident_ticket(status);
CREATE INDEX idx_incident_ticket_priority ON ims_incident_ticket(priority);
CREATE INDEX idx_incident_ticket_created_by ON ims_incident_ticket(created_by);
CREATE INDEX idx_incident_ticket_assigned_to ON ims_incident_ticket(assigned_to);
CREATE INDEX idx_incident_ticket_category ON ims_incident_ticket(category_id);
CREATE INDEX idx_ticket_assignment_ticket ON ims_ticket_assignment(ticket_id);
CREATE INDEX idx_ticket_assignment_employee ON ims_ticket_assignment(employee_id);
CREATE INDEX idx_attachment_ticket ON ims_attachment(ticket_id);
CREATE INDEX idx_attachment_uploaded_by ON ims_attachment(uploaded_by);
CREATE INDEX idx_auth_token_user ON ims_auth_token(user_id);
CREATE INDEX idx_employee_auth_active ON ims_employee_auth(active);
