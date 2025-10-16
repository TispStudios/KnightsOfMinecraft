-- Script de inicialização do MySQL para KnightsOfMinecraft
-- Cria os bancos de dados necessários

CREATE DATABASE IF NOT EXISTS `kom` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `bungee` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `komtestes` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Garantir permissões para o usuário root
GRANT ALL PRIVILEGES ON `kom`.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON `bungee`.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON `komtestes`.* TO 'root'@'%';

-- Garantir permissões para o usuário kom
GRANT ALL PRIVILEGES ON `kom`.* TO 'kom'@'%';
GRANT ALL PRIVILEGES ON `bungee`.* TO 'kom'@'%';
GRANT ALL PRIVILEGES ON `komtestes`.* TO 'kom'@'%';

FLUSH PRIVILEGES;
