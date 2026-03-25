# IMS Database Entity Relationship Diagram

erDiagram
    EMPLOYEE ||--o{ EMPLOYEE_AUTH : has
    EMPLOYEE ||--o{ INCIDENT_TICKET : creates
    EMPLOYEE ||--o{ INCIDENT_TICKET : "assigned-to"
    EMPLOYEE ||--o{ TICKET_ASSIGNMENT : assigned
    EMPLOYEE ||--o{ TICKET_ASSIGNMENT_AUDIT : "assigned-by"
    EMPLOYEE ||--o{ TICKET_ASSIGNMENT_AUDIT : "assigned-to"
    EMPLOYEE ||--o{ ATTACHMENT : uploads
    EMPLOYEE ||--o{ AUTH_TOKEN : generates
    
    INCIDENT_TICKET ||--o{ CATEGORY : belongs-to
    INCIDENT_TICKET ||--o{ SLA : references
    INCIDENT_TICKET ||--o{ TICKET_ASSIGNMENT : has
    INCIDENT_TICKET ||--o{ TICKET_ASSIGNMENT_AUDIT : has
    INCIDENT_TICKET ||--o{ ATTACHMENT : "has-files"

    TICKET_ASSIGNMENT ||--|| EMPLOYEE : "assigned-to"
    TICKET_ASSIGNMENT_AUDIT ||--|| EMPLOYEE : "assigned-by"
    TICKET_ASSIGNMENT_AUDIT ||--|| EMPLOYEE : "assigned-to"
    ATTACHMENT ||--|| EMPLOYEE : "uploaded-by"
    AUTH_TOKEN ||--|| EMPLOYEE : "for-user"

    EMPLOYEE {
        bigint employee_id PK
        string name
        string email UK
        string role
    }

    EMPLOYEE_AUTH {
        bigint employee_id PK, FK
        string password
        boolean active
    }

    INCIDENT_TICKET {
        bigint ticket_id PK
        string title
        string priority
        string status
        boolean approved
        timestamp created_at
        timestamp updated_at
        timestamp closed_at
        bigint created_by FK
        bigint assigned_to FK
        bigint closed_by FK
        bigint category_id FK
        bigint sla_id FK
    }

    CATEGORY {
        bigint category_id PK
        string category_name UK
    }

    SLA {
        bigint sla_id PK
        string priority
        int resolution_time_hours
    }

    TICKET_ASSIGNMENT {
        bigint assignment_id PK
        bigint ticket_id FK
        bigint employee_id FK
        timestamp assigned_at
        string comment
    }

    TICKET_ASSIGNMENT_AUDIT {
        bigint audit_id PK
        bigint ticket_id FK
        bigint assigned_by FK
        bigint assigned_to FK
        timestamp assigned_at
        timestamp updated_at
        timestamp closed_at
    }

    ATTACHMENT {
        bigint attachment_id PK
        string file_name
        string file_path
        string file_type
        timestamp uploaded_at
        bigint ticket_id FK
        bigint uploaded_by FK
    }

    AUTH_TOKEN {
        bigint id PK
        string token UK
        bigint user_id FK
        timestamp created_at
        timestamp expires_at
        boolean is_expired
        boolean is_revoked
    }
