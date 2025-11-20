-- Seller 1: TechStore_UY
INSERT INTO users (id, username, email, password, first_name, last_name, phone) VALUES (001, 'techstore_uy', 'techstore@example.com', 'password123', 'Tech', 'Store', '+598 99 123 456');

-- Seller 2: BusinessTech_Pro
INSERT INTO users (id, username, email, password, first_name, last_name, phone) VALUES (002, 'businesstech_pro', 'businesstech@example.com', 'password123', 'Business', 'Tech', '+598 99 654 321');

-- Buyer 1: Juan Martínez
INSERT INTO users (id, username, email, password, first_name, last_name, phone) VALUES (003, 'juan_m', 'juan.m@example.com', 'password123', 'Juan', 'Martínez', '+598 99 111 222');

-- Buyer 2: María Rodríguez
INSERT INTO users (id, username, email, password, first_name, last_name, phone) VALUES (004, 'maria_r', 'maria.r@example.com', 'password123', 'María', 'Rodríguez', '+598 99 333 444');

-- Buyer 3: Carlos Pérez
INSERT INTO users (id, username, email, password, first_name, last_name, phone) VALUES (005, 'carlos_p', 'carlos.p@example.com', 'password123', 'Carlos', 'Pérez', '+598 99 555 666');

COMMIT;