CREATE TABLE IF NOT EXISTS employees (
    id BIGINT PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    password VARCHAR(128) NOT NULL,
    full_name VARCHAR(128) NOT NULL,
    email VARCHAR(128) NOT NULL,
    department VARCHAR(64) NOT NULL,
    position VARCHAR(128) NOT NULL,
    phone VARCHAR(32) NOT NULL,
    emergency_contact VARCHAR(128) NOT NULL,
    role VARCHAR(32) NOT NULL,
    is_salary_auditor BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS payroll_records (
    record_id BIGINT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    employee_name VARCHAR(128) NOT NULL,
    department VARCHAR(64) NOT NULL,
    pay_period VARCHAR(32) NOT NULL,
    base_salary DOUBLE PRECISION NOT NULL,
    bonus DOUBLE PRECISION NOT NULL,
    net_pay DOUBLE PRECISION NOT NULL,
    bank_account_number VARCHAR(32) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE IF NOT EXISTS support_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author VARCHAR(64) NOT NULL,
    title VARCHAR(256) NOT NULL,
    content CLOB NOT NULL,
    category VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp VARCHAR(64) NOT NULL,
    actor VARCHAR(64) NOT NULL,
    action VARCHAR(64) NOT NULL,
    target_resource VARCHAR(128) NOT NULL,
    details CLOB NOT NULL
);

-- Seed initial corporate records
MERGE INTO employees KEY(id) VALUES
(100000000001, 'jdoe', 'welcome123', 'John Doe', 'jdoe@apexcorp.internal', 'Engineering', 'Senior Software Engineer', '+1-555-0101', 'Jane Doe (+1-555-0102)', 'ROLE_EMPLOYEE', FALSE),
(100000000002, 'asmith', 'welcome123', 'Alice Smith', 'asmith@apexcorp.internal', 'Marketing', 'Brand Specialist', '+1-555-0103', 'Bob Smith (+1-555-0104)', 'ROLE_EMPLOYEE', FALSE),
(100000000003, 'mmanager', 'manage2026!', 'Mark Vance', 'mvance@apexcorp.internal', 'Finance', 'Department Director', '+1-555-0105', 'Mary Vance (+1-555-0106)', 'ROLE_MANAGER', TRUE),
(100000000004, 'admin', 'ApexSuperSec99!', 'Elena Rostova', 'erostova@apexcorp.internal', 'Executive', 'Chief Security Officer', '+1-555-0107', 'Alex Rostov (+1-555-0108)', 'ROLE_ADMIN', TRUE);

MERGE INTO payroll_records KEY(record_id) VALUES
(500000000001, 100000000001, 'John Doe', 'Engineering', '2026-10', 8500.0, 1200.0, 9700.0, '9876543210'),
(500000000005, 100000000001, 'John Doe', 'Engineering', '2026-09', 8500.0, 0.0, 8500.0, '9876543210'),
(500000000006, 100000000001, 'John Doe', 'Engineering', '2026-08', 8500.0, 500.0, 9000.0, '9876543210'),
(500000000007, 100000000001, 'John Doe', 'Engineering', '2026-07', 8200.0, 0.0, 8200.0, '9876543210'),
(500000000002, 100000000002, 'Alice Smith', 'Marketing', '2026-10', 7200.0, 800.0, 8000.0, '8765432109'),
(500000000008, 100000000002, 'Alice Smith', 'Marketing', '2026-09', 7200.0, 0.0, 7200.0, '8765432109'),
(500000000009, 100000000002, 'Alice Smith', 'Marketing', '2026-08', 7000.0, 400.0, 7400.0, '8765432109'),
(500000000003, 100000000003, 'Mark Vance', 'Finance', '2026-10', 14500.0, 4500.0, 19000.0, '7654321098'),
(500000000010, 100000000003, 'Mark Vance', 'Finance', '2026-09', 14500.0, 1000.0, 15500.0, '7654321098'),
(500000000011, 100000000003, 'Mark Vance', 'Finance', '2026-08', 14500.0, 1500.0, 16000.0, '7654321098'),
(500000000012, 100000000003, 'Mark Vance', 'Finance', '2026-07', 14000.0, 0.0, 14000.0, '7654321098'),
(500000000013, 100000000003, 'Mark Vance', 'Finance', '2026-06', 14000.0, 2000.0, 16000.0, '7654321098'),
(500000000004, 100000000004, 'Elena Rostova', 'Executive', '2026-10', 32000.0, 25000.0, 57000.0, '1122334455'),
(500000000014, 100000000004, 'Elena Rostova', 'Executive', '2026-09', 32000.0, 10000.0, 42000.0, '1122334455');

MERGE INTO support_tickets KEY(id) VALUES
(1, 'asmith', 'Updated Holiday Schedule', 'Please review the revised Q4 corporate holiday calendar on the intranet portal.', 'HR & Benefits', 'PUBLISHED', '2026-10-15 09:30:00'),
(2, 'jdoe', 'Engineering Architecture Sync', 'Weekly platform architecture review will move to Thursdays at 11:00 EST.', 'Engineering', 'PUBLISHED', '2026-10-22 14:15:00'),
(3, 'Corporate Comms', 'Quarterly All-Hands Meeting', 'The Q4 corporate all-hands will be held virtually on Thursday at 15:00 EST. Please register on the corporate calendar.', 'Company News', 'PUBLISHED', '2026-11-01 10:00:00');

MERGE INTO audit_logs KEY(id) VALUES
(1, '2026-11-01 08:15:22', 'admin', 'POLICY_UPDATE', 'FirewallRule#402', 'Updated external ingress rules for remote office subnet'),
(2, '2026-11-02 11:42:01', 'mmanager', 'PAYROLL_APPROVE', 'Batch#2026-10', 'Approved monthly payroll dispersion batch for Finance and Operations'),
(3, '2026-11-03 16:05:19', 'admin', 'USER_ROLE_CHANGE', 'User#100000000003', 'Elevated Mark Vance to Finance auditor role');
