CREATE DATABASE IF NOT EXISTS levelupgamer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'levelup'@'localhost' IDENTIFIED BY 'CAMBIAR_CLAVE';
GRANT ALL PRIVILEGES ON levelupgamer.* TO 'levelup'@'localhost';
