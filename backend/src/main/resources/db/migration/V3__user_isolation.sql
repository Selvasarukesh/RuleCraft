-- V3__user_isolation.sql
-- Add user isolation: make group names unique per user, add indexes, add created_by to evaluation_log

-- Drop existing unique constraint on rule_groups.name (find by column)
DO $$
DECLARE
    constraint_name text;
BEGIN
    SELECT con.conname INTO constraint_name
    FROM pg_constraint con
    JOIN pg_class rel ON rel.oid = con.conrelid
    JOIN pg_attribute att ON att.attrelid = con.conrelid AND att.attnum = ANY(con.conkey)
    WHERE rel.relname = 'rule_groups'
      AND att.attname = 'name'
      AND con.contype = 'u';
    
    IF constraint_name IS NOT NULL THEN
        EXECUTE 'ALTER TABLE rule_groups DROP CONSTRAINT ' || constraint_name;
    END IF;
END $$;

-- Add new unique constraint on (name, created_by)
ALTER TABLE rule_groups ADD CONSTRAINT rule_groups_name_created_by_key UNIQUE (name, created_by);

-- Add created_by to evaluation_log
ALTER TABLE evaluation_log ADD COLUMN created_by VARCHAR(100);

-- Add index for performance
CREATE INDEX idx_rule_groups_created_by ON rule_groups(created_by);
CREATE INDEX idx_rules_created_by ON rules(created_by);
CREATE INDEX idx_evaluation_log_created_by ON evaluation_log(created_by);