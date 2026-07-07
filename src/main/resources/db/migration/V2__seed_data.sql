-- ============================================================================
-- V2: Seed data - roles, default admin user, Indian GST state codes
-- ============================================================================

INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Full system access'),
    ('MANAGER', 'Trips, invoices, reports'),
    ('OPERATOR', 'Daily entry, checkpoints, expenses only'),
    ('ACCOUNTANT', 'Invoices, payments, salary');

-- Default admin user. Username: admin / Password: Admin@123
-- CHANGE THIS PASSWORD IMMEDIATELY after first login in any non-dev environment.
INSERT INTO users (username, password_hash, full_name, email, enabled, created_by, updated_by)
VALUES (
    'admin',
    '$2b$10$YQwax1FkgRXBLVJqo/4clOGukw.VlHxhgrJvqH3dwOHXXEr.KdXGK',
    'System Administrator',
    'admin@logistics.local',
    true,
    'system',
    'system'
);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

-- Indian GST state / UT codes (as per CBIC state code list)
INSERT INTO state_codes (gst_state_code, state_name) VALUES
    ('01', 'Jammu and Kashmir'),
    ('02', 'Himachal Pradesh'),
    ('03', 'Punjab'),
    ('04', 'Chandigarh'),
    ('05', 'Uttarakhand'),
    ('06', 'Haryana'),
    ('07', 'Delhi'),
    ('08', 'Rajasthan'),
    ('09', 'Uttar Pradesh'),
    ('10', 'Bihar'),
    ('11', 'Sikkim'),
    ('12', 'Arunachal Pradesh'),
    ('13', 'Nagaland'),
    ('14', 'Manipur'),
    ('15', 'Mizoram'),
    ('16', 'Tripura'),
    ('17', 'Meghalaya'),
    ('18', 'Assam'),
    ('19', 'West Bengal'),
    ('20', 'Jharkhand'),
    ('21', 'Odisha'),
    ('22', 'Chhattisgarh'),
    ('23', 'Madhya Pradesh'),
    ('24', 'Gujarat'),
    ('25', 'Daman and Diu'),
    ('26', 'Dadra and Nagar Haveli'),
    ('27', 'Maharashtra'),
    ('28', 'Andhra Pradesh (Old)'),
    ('29', 'Karnataka'),
    ('30', 'Goa'),
    ('31', 'Lakshadweep'),
    ('32', 'Kerala'),
    ('33', 'Tamil Nadu'),
    ('34', 'Puducherry'),
    ('35', 'Andaman and Nicobar Islands'),
    ('36', 'Telangana'),
    ('37', 'Andhra Pradesh'),
    ('38', 'Ladakh');
