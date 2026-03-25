# IMS Database Schema Documentation

## Overview
This document describes the PostgreSQL schema for the Incident Management System (IMS).

---

## Tables

### 1. **ims_employees**
Stores employee profile information.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| employee_id | BIGINT | No | Yes | Primary Key |
| name | VARCHAR | No | | - |
| email | VARCHAR | No | | UNIQUE |
| role | VARCHAR | No | | - |

**Roles:** ADMIN, AGENT, USER, MANAGER

---

### 2. **ims_employee_auth**
Stores employee authentication credentials.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| employee_id | BIGINT | No | Yes | PK, FK(ims_employees) |
| password | VARCHAR | No | | Hashed Password |
| active | BOOLEAN | No | | - |

---

### 3. **ims_category**
Stores ticket categories (Bug, Feature, Enhancement, etc.).

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| category_id | BIGINT | No | Yes | Primary Key |
| category_name | VARCHAR | No | | UNIQUE |

---

### 4. **ims_sla**
Stores Service Level Agreement rules based on priority.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| sla_id | BIGINT | No | Yes | Primary Key |
| priority | VARCHAR | No | | - |
| resolution_time_hours | INTEGER | No | | - |

**Priorities:** CRITICAL, HIGH, MEDIUM, LOW

---

### 5. **ims_incident_ticket**
Stores incident/ticket information (core table).

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| ticket_id | BIGINT | No | Yes | Primary Key |
| title | VARCHAR | No | | - |
| priority | VARCHAR | No | | - |
| status | VARCHAR | No | | - |
| approved | BOOLEAN | No | | Default: false |
| created_at | TIMESTAMP | No | | - |
| updated_at | TIMESTAMP | Yes | | - |
| closed_at | TIMESTAMP | Yes | | - |
| created_by | BIGINT | No | | FK(ims_employees) |
| assigned_to | BIGINT | Yes | | FK(ims_employees) |
| closed_by | BIGINT | Yes | | FK(ims_employees) |
| category_id | BIGINT | No | | FK(ims_category) |
| sla_id | BIGINT | No | | FK(ims_sla) |

**Status:** OPEN, IN_PROGRESS, ON_HOLD, RESOLVED, CLOSED, REJECTED

---

### 6. **ims_ticket_assignment**
Tracks ticket assignments to agents.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| assignment_id | BIGINT | No | Yes | Primary Key |
| ticket_id | BIGINT | No | | FK(ims_incident_ticket) |
| employee_id | BIGINT | No | | FK(ims_employees) |
| assigned_at | TIMESTAMP | No | | - |
| comment | VARCHAR | Yes | | Optional assignment notes |

---

### 7. **ticket_assignment_audit**
Audit trail for ticket assignments.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| audit_id | BIGINT | No | Yes | Primary Key |
| ticket_id | BIGINT | No | | FK(ims_incident_ticket) |
| assigned_by | BIGINT | No | | FK(ims_employees) |
| assigned_to | BIGINT | No | | FK(ims_employees) |
| assigned_at | TIMESTAMP | No | | - |
| updated_at | TIMESTAMP | Yes | | - |
| closed_at | TIMESTAMP | Yes | | - |

---

### 8. **ims_attachment**
Stores file attachments related to tickets.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| attachment_id | BIGINT | No | Yes | Primary Key |
| file_name | VARCHAR | No | | - |
| file_path | VARCHAR | No | | - |
| file_type | VARCHAR | Yes | | MIME type |
| uploaded_at | TIMESTAMP | No | | - |
| ticket_id | BIGINT | No | | FK(ims_incident_ticket) |
| uploaded_by | BIGINT | No | | FK(ims_employees) |

---

### 9. **ims_auth_token**
Stores JWT authentication tokens.

| Column | Type | Nullable | PK | Constraints |
|--------|------|----------|----|----|
| id | BIGINT | No | Yes | Primary Key |
| token | VARCHAR | No | | UNIQUE |
| user_id | BIGINT | No | | FK(ims_employees) |
| created_at | TIMESTAMP | No | | - |
| expires_at | TIMESTAMP | No | | - |
| is_expired | BOOLEAN | No | | - |
| is_revoked | BOOLEAN | No | | - |

---

## Key Relationships

```
ims_employees
    ├── ims_employee_auth (1:1)
    ├── ims_incident_ticket (1:M as created_by)
    ├── ims_incident_ticket (1:M as assigned_to)
    ├── ims_ticket_assignment (1:M)
    ├── ims_attachment (1:M as uploaded_by)
    └── ims_auth_token (1:M)

ims_incident_ticket
    ├── ims_category (M:1)
    ├── ims_sla (M:1)
    ├── ims_ticket_assignment (1:M)
    ├── ticket_assignment_audit (1:M)
    └── ims_attachment (1:M)

ims_ticket_assignment
    └── ims_incident_ticket (M:1)
    └── ims_employees (M:1)
```

---

## Indexes for Performance

| Index Name | Table | Columns | Type |
|---|---|---|---|
| idx_incident_ticket_status | ims_incident_ticket | status | Regular |
| idx_incident_ticket_priority | ims_incident_ticket | priority | Regular |
| idx_incident_ticket_created_by | ims_incident_ticket | created_by | Regular |
| idx_incident_ticket_assigned_to | ims_incident_ticket | assigned_to | Regular |
| idx_incident_ticket_category | ims_incident_ticket | category_id | Regular |
| idx_ticket_assignment_ticket | ims_ticket_assignment | ticket_id | Regular |
| idx_ticket_assignment_employee | ims_ticket_assignment | employee_id | Regular |
| idx_attachment_ticket | ims_attachment | ticket_id | Regular |
| idx_attachment_uploaded_by | ims_attachment | uploaded_by | Regular |
| idx_auth_token_user | ims_auth_token | user_id | Regular |
| idx_employee_auth_active | ims_employee_auth | active | Regular |

---

## Sample Queries

### Get all open tickets for a user
```sql
SELECT * FROM ims_incident_ticket 
WHERE status = 'OPEN' AND assigned_to = ?;
```

### Get assignment history for a ticket
```sql
SELECT aaa.*, e1.name as assigned_by_name, e2.name as assigned_to_name
FROM ticket_assignment_audit aaa
JOIN ims_employees e1 ON aaa.assigned_by = e1.employee_id
JOIN ims_employees e2 ON aaa.assigned_to = e2.employee_id
WHERE aaa.ticket_id = ?
ORDER BY aaa.assigned_at DESC;
```

### Get ticket attachments
```sql
SELECT * FROM ims_attachment 
WHERE ticket_id = ? 
ORDER BY uploaded_at DESC;
```

---

## Total Tables: 9
## Total Rows: 0 (Empty database)
