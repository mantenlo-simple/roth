INSERT INTO domain
   (domain_name, description, pwd_min_length, pwd_require_mixed, pwd_require_number, pwd_require_special, pwd_shelf_life, pwd_remember_count, pwd_source, pwd_allow_reset, pwd_challenge_min, pwd_max_expired_age, lockout_count, lockout_time, protect, created_by, created_dts, updated_by, updated_dts)
VALUES
   ('default', 'Default Domain', '8', 'Y', 'Y', 'Y', '90', '3', NULL, 'Y', '1', '3', '5', '5', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00')