-- V2__sample_data.sql
-- Demo rule groups and rules so the app is usable immediately on first run

-- ── Group 1: E-Commerce Pricing ─────────────────────────────────────────────
INSERT INTO rule_groups (id, name, description, project_name, enabled, created_by)
VALUES (
  'a1000000-0000-0000-0000-000000000001',
  'ecommerce-pricing',
  'Discount and badge rules for the e-commerce platform',
  'E-Commerce App',
  true,
  'admin'
);

-- Rule 1: Premium India user
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000001',
  'a1000000-0000-0000-0000-000000000001',
  'Premium India Discount',
  'Gold badge + 10% discount for premium users from India',
  100,
  true,
  'FIRST_MATCH',
  '{"discount": "10%", "badge": "GOLD", "supportLevel": "PRIORITY", "freeShipping": true, "message": "Welcome {{userType}} member from {{country}}!"}',
  'admin'
);

-- Root AND condition
INSERT INTO conditions (id, rule_id, parent_id, condition_type, display_order)
VALUES ('c1000000-0000-0000-0000-000000000001', 'b1000000-0000-0000-0000-000000000001', NULL, 'AND', 0);

-- Child: userType = PREMIUM
INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES (
  'c1000000-0000-0000-0000-000000000002',
  'b1000000-0000-0000-0000-000000000001',
  'c1000000-0000-0000-0000-000000000001',
  'LEAF', 'userType', 'EQUALS', 'PREMIUM', 'STRING', 0
);

-- Child: country = IN
INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES (
  'c1000000-0000-0000-0000-000000000003',
  'b1000000-0000-0000-0000-000000000001',
  'c1000000-0000-0000-0000-000000000001',
  'LEAF', 'country', 'EQUALS', 'IN', 'STRING', 1
);

-- Rule 2: Senior citizen
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000002',
  'a1000000-0000-0000-0000-000000000001',
  'Senior Citizen Discount',
  '15% discount for users aged 60+',
  90,
  true,
  'FIRST_MATCH',
  '{"discount": "15%", "badge": "SILVER", "supportLevel": "STANDARD", "freeShipping": true, "message": "Senior discount applied for {{country}} member!"}',
  'admin'
);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES (
  'c1000000-0000-0000-0000-000000000004',
  'b1000000-0000-0000-0000-000000000002',
  NULL, 'LEAF', 'age', 'GREATER_THAN_OR_EQUAL', '60', 'NUMBER', 0
);

-- Rule 3: Basic user - any country
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000003',
  'a1000000-0000-0000-0000-000000000001',
  'Basic User Default',
  'Default response for basic users',
  10,
  true,
  'FIRST_MATCH',
  '{"discount": "2%", "badge": "BRONZE", "supportLevel": "STANDARD", "freeShipping": false, "message": "Welcome {{userType}} member!"}',
  'admin'
);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES (
  'c1000000-0000-0000-0000-000000000005',
  'b1000000-0000-0000-0000-000000000003',
  NULL, 'LEAF', 'userType', 'EQUALS', 'BASIC', 'STRING', 0
);

-- ── Group 2: Loan Eligibility ─────────────────────────────────────────────
INSERT INTO rule_groups (id, name, description, project_name, enabled, created_by)
VALUES (
  'a1000000-0000-0000-0000-000000000002',
  'loan-eligibility',
  'Determine loan eligibility and limits based on applicant profile',
  'Banking App',
  true,
  'admin'
);

-- Rule: High earner eligible for premium loan
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000004',
  'a1000000-0000-0000-0000-000000000002',
  'Premium Loan Eligible',
  'High salary + good credit score = premium loan',
  100,
  true,
  'FIRST_MATCH',
  '{"eligible": true, "loanType": "PREMIUM", "maxAmount": 5000000, "interestRate": "8.5%", "tenure": "30 years", "message": "Congratulations! You qualify for a premium home loan."}',
  'admin'
);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, display_order)
VALUES ('c1000000-0000-0000-0000-000000000010', 'b1000000-0000-0000-0000-000000000004', NULL, 'AND', 0);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES
  ('c1000000-0000-0000-0000-000000000011', 'b1000000-0000-0000-0000-000000000004', 'c1000000-0000-0000-0000-000000000010', 'LEAF', 'monthlySalary', 'GREATER_THAN', '100000', 'NUMBER', 0),
  ('c1000000-0000-0000-0000-000000000012', 'b1000000-0000-0000-0000-000000000004', 'c1000000-0000-0000-0000-000000000010', 'LEAF', 'creditScore', 'GREATER_THAN_OR_EQUAL', '750', 'NUMBER', 1),
  ('c1000000-0000-0000-0000-000000000013', 'b1000000-0000-0000-0000-000000000004', 'c1000000-0000-0000-0000-000000000010', 'LEAF', 'age', 'LESS_THAN', '55', 'NUMBER', 2);

-- Rule: Standard loan
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000005',
  'a1000000-0000-0000-0000-000000000002',
  'Standard Loan Eligible',
  'Moderate salary qualifies for standard loan',
  50,
  true,
  'FIRST_MATCH',
  '{"eligible": true, "loanType": "STANDARD", "maxAmount": 2000000, "interestRate": "10.5%", "tenure": "20 years", "message": "You qualify for a standard home loan."}',
  'admin'
);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, display_order)
VALUES ('c1000000-0000-0000-0000-000000000014', 'b1000000-0000-0000-0000-000000000005', NULL, 'AND', 0);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES
  ('c1000000-0000-0000-0000-000000000015', 'b1000000-0000-0000-0000-000000000005', 'c1000000-0000-0000-0000-000000000014', 'LEAF', 'monthlySalary', 'GREATER_THAN_OR_EQUAL', '50000', 'NUMBER', 0),
  ('c1000000-0000-0000-0000-000000000016', 'b1000000-0000-0000-0000-000000000005', 'c1000000-0000-0000-0000-000000000014', 'LEAF', 'creditScore', 'GREATER_THAN_OR_EQUAL', '650', 'NUMBER', 1);

-- Rule: Not eligible
INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000006',
  'a1000000-0000-0000-0000-000000000002',
  'Not Eligible',
  'Default rejection for applicants not meeting criteria',
  1,
  true,
  'FIRST_MATCH',
  '{"eligible": false, "loanType": "NONE", "maxAmount": 0, "message": "Sorry, you do not meet our current loan eligibility criteria."}',
  'admin'
);
-- No conditions = always fires (default fallback)

-- ── Group 3: HR Leave Approval ───────────────────────────────────────────────
INSERT INTO rule_groups (id, name, description, project_name, enabled, created_by)
VALUES (
  'a1000000-0000-0000-0000-000000000003',
  'hr-leave-approval',
  'Auto-approve or escalate leave requests based on policy',
  'HR System',
  true,
  'admin'
);

INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000007',
  'a1000000-0000-0000-0000-000000000003',
  'Auto Approve Short Leave',
  'Automatically approve leave of 2 days or less for tenured employees',
  100,
  true,
  'FIRST_MATCH',
  '{"approved": true, "approvalType": "AUTO", "message": "Leave auto-approved for {{employeeId}}. Enjoy your time off!", "approvedBy": "HR System", "approvedAt": "{{TODAY}}"}',
  'admin'
);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, display_order)
VALUES ('c1000000-0000-0000-0000-000000000020', 'b1000000-0000-0000-0000-000000000007', NULL, 'AND', 0);

INSERT INTO conditions (id, rule_id, parent_id, condition_type, field_name, operator, field_value, field_type, display_order)
VALUES
  ('c1000000-0000-0000-0000-000000000021', 'b1000000-0000-0000-0000-000000000007', 'c1000000-0000-0000-0000-000000000020', 'LEAF', 'leaveDays', 'LESS_THAN_OR_EQUAL', '2', 'NUMBER', 0),
  ('c1000000-0000-0000-0000-000000000022', 'b1000000-0000-0000-0000-000000000007', 'c1000000-0000-0000-0000-000000000020', 'LEAF', 'tenureYears', 'GREATER_THAN', '1', 'NUMBER', 1),
  ('c1000000-0000-0000-0000-000000000023', 'b1000000-0000-0000-0000-000000000007', 'c1000000-0000-0000-0000-000000000020', 'LEAF', 'leaveBalance', 'GREATER_THAN_OR_EQUAL', '2', 'NUMBER', 2);

INSERT INTO rules (id, group_id, name, description, priority, enabled, fire_mode, output_template, created_by)
VALUES (
  'b1000000-0000-0000-0000-000000000008',
  'a1000000-0000-0000-0000-000000000003',
  'Escalate to Manager',
  'Escalate long leaves or new employees to manager for approval',
  10,
  true,
  'FIRST_MATCH',
  '{"approved": false, "approvalType": "ESCALATED", "message": "Leave request for {{employeeId}} requires manager approval.", "escalatedTo": "LINE_MANAGER", "reason": "Extended leave or new employee"}',
  'admin'
);
-- No conditions = catches all remaining cases

-- Audit log entries for the sample data
INSERT INTO audit_log (entity_type, entity_id, action, changed_by, details)
VALUES
  ('RULE_GROUP', 'a1000000-0000-0000-0000-000000000001', 'CREATED', 'system', 'Sample group created on startup'),
  ('RULE_GROUP', 'a1000000-0000-0000-0000-000000000002', 'CREATED', 'system', 'Sample group created on startup'),
  ('RULE_GROUP', 'a1000000-0000-0000-0000-000000000003', 'CREATED', 'system', 'Sample group created on startup');
