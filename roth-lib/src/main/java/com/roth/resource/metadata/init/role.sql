INSERT INTO role
   (role_name, description, protect, created_by, created_dts, updated_by, updated_dts)
VALUES
   ('Anonymous', 'Represents an unauthenticated user.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('Authenticated', 'Represents an authenticated user.  All users have this role assigned automatically.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('manager-gui', 'Tomcat internal role for use with the Tomcat manager, if deployed.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('SystemAdmin', 'Allows administration of system settings.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('SecurityAdmin', 'Allows management of domains, groups, users, and roles.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('PortalAdmin', 'Allows management of portlets, books, desktops, and themes.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('DomainAdmin', 'Allows management of users and groups specific to the admin''s own domain.', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00'),
   ('GroupAdmin', 'Allows the creation of users in the admin''s own domain, and the assigment and revocation of specific groups to users (see documentation for details).', 'Y', 'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00')