-- data.sql - Initial data setup for roles and permissions
-- For user-management module in gradlemedium207 application
-- This script creates the initial set of roles and permissions for the application

-- Clear existing data to prevent duplicates (but preserve IDs using where clauses)
DELETE FROM user_role WHERE 1=1;
DELETE FROM role_permission WHERE 1=1;
DELETE FROM permission WHERE 1=1;
DELETE FROM role WHERE 1=1;

-- Default users will be managed through application logic for security
-- We are only inserting roles and permissions initially

-- Insert default roles
-- ID values are explicit for clarity and to ensure consistent relationships
INSERT INTO role (id, name, description, created_at, updated_at) VALUES 
(1, 'ROLE_ADMIN', 'Administrator with full system access', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(2, 'ROLE_USER', 'Standard user with basic privileges', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(3, 'ROLE_MANAGER', 'Manager with elevated privileges', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(4, 'ROLE_SUPPORT', 'Customer support with user management capabilities', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(5, 'ROLE_READONLY', 'Read-only access to system resources', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP());

-- Insert permissions for user management
-- Permissions follow a resource:action naming convention
INSERT INTO permission (id, name, description, resource, action, created_at, updated_at) VALUES 
-- User resource permissions
(1, 'user:create', 'Create new users', 'user', 'create', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(2, 'user:read', 'View user information', 'user', 'read', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(3, 'user:update', 'Update user information', 'user', 'update', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(4, 'user:delete', 'Delete users', 'user', 'delete', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(5, 'user:list', 'List all users', 'user', 'list', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Role resource permissions
(6, 'role:create', 'Create new roles', 'role', 'create', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(7, 'role:read', 'View role information', 'role', 'read', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(8, 'role:update', 'Update role information', 'role', 'update', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(9, 'role:delete', 'Delete roles', 'role', 'delete', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(10, 'role:list', 'List all roles', 'role', 'list', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(11, 'role:assign', 'Assign roles to users', 'role', 'assign', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Permission resource permissions
(12, 'permission:create', 'Create new permissions', 'permission', 'create', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(13, 'permission:read', 'View permission information', 'permission', 'read', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(14, 'permission:update', 'Update permission information', 'permission', 'update', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(15, 'permission:delete', 'Delete permissions', 'permission', 'delete', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(16, 'permission:list', 'List all permissions', 'permission', 'list', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(17, 'permission:assign', 'Assign permissions to roles', 'permission', 'assign', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- User profile permissions
(18, 'profile:read', 'View user profiles', 'profile', 'read', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(19, 'profile:update', 'Update user profiles', 'profile', 'update', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(20, 'profile:delete', 'Delete user profiles', 'profile', 'delete', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Authentication permissions
(21, 'auth:token', 'Generate authentication tokens', 'auth', 'token', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(22, 'auth:refresh', 'Refresh authentication tokens', 'auth', 'refresh', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(23, 'auth:revoke', 'Revoke authentication tokens', 'auth', 'revoke', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Session management permissions
(24, 'session:list', 'List user sessions', 'session', 'list', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(25, 'session:terminate', 'Terminate user sessions', 'session', 'terminate', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Audit log permissions
(26, 'audit:read', 'View audit logs', 'audit', 'read', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(27, 'audit:export', 'Export audit logs', 'audit', 'export', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),

-- Password management permissions
(28, 'password:reset', 'Reset user passwords', 'password', 'reset', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(29, 'password:change', 'Change own password', 'password', 'change', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP()),
(30, 'password:policy', 'Manage password policies', 'password', 'policy', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP());

-- Assign permissions to roles
-- ROLE_ADMIN has all permissions
INSERT INTO role_permission (role_id, permission_id) 
SELECT 1, id FROM permission;

-- ROLE_USER has basic user permissions
INSERT INTO role_permission (role_id, permission_id) VALUES
(2, 2),  -- user:read
(2, 18), -- profile:read
(2, 19), -- profile:update
(2, 21), -- auth:token
(2, 22), -- auth:refresh
(2, 29); -- password:change

-- ROLE_MANAGER has elevated privileges
INSERT INTO role_permission (role_id, permission_id) VALUES
(3, 1),  -- user:create
(3, 2),  -- user:read
(3, 3),  -- user:update
(3, 5),  -- user:list
(3, 7),  -- role:read
(3, 10), -- role:list
(3, 11), -- role:assign
(3, 13), -- permission:read
(3, 16), -- permission:list
(3, 18), -- profile:read
(3, 19), -- profile:update
(3, 21), -- auth:token
(3, 22), -- auth:refresh
(3, 23), -- auth:revoke
(3, 24), -- session:list
(3, 25), -- session:terminate
(3, 26), -- audit:read
(3, 28), -- password:reset
(3, 29); -- password:change

-- ROLE_SUPPORT has user management capabilities
INSERT INTO role_permission (role_id, permission_id) VALUES
(4, 2),  -- user:read
(4, 3),  -- user:update
(4, 5),  -- user:list
(4, 7),  -- role:read
(4, 10), -- role:list
(4, 18), -- profile:read
(4, 21), -- auth:token
(4, 22), -- auth:refresh
(4, 24), -- session:list
(4, 26), -- audit:read
(4, 28), -- password:reset
(4, 29); -- password:change

-- ROLE_READONLY has only read permissions
INSERT INTO role_permission (role_id, permission_id) VALUES
(5, 2),  -- user:read
(5, 5),  -- user:list
(5, 7),  -- role:read
(5, 10), -- role:list
(5, 13), -- permission:read
(5, 16), -- permission:list
(5, 18), -- profile:read
(5, 21), -- auth:token
(5, 22), -- auth:refresh
(5, 26); -- audit:read

-- Comment for initial admin user creation (handled by application)
-- The application will create an initial admin user during bootstrap
-- This is handled in code rather than in SQL for security reasons
-- FIXME: Ensure the admin user creation logic is implemented in application bootstrap

-- TODO: Consider adding tenant-specific roles for multi-tenancy support
-- TODO: Add more granular permissions for specific operations as needed
-- TODO: Review role-permission assignments for security compliance