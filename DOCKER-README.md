# Docker Setup - KnightsOfMinecraft

## Como usar o MySQL com Docker

### Pré-requisitos
- Docker instalado
- Docker Compose instalado

### Importante para Mac M1/M2/M3 (ARM64)
Este docker-compose usa MySQL 8.0 com emulação x86 (`platform: linux/amd64`) para garantir compatibilidade.
A primeira inicialização pode ser um pouco mais lenta devido à emulação.

### Iniciar o MySQL

1. No diretório raiz do projeto, execute:
```bash
docker-compose up -d
```

2. Verificar se o container está rodando:
```bash
docker-compose ps
```

3. Ver os logs do MySQL:
```bash
docker-compose logs -f mysql
```

### Configurações do Banco de Dados

- **Host**: localhost
- **Porta**: 3306
- **Databases criados automaticamente**:
  - `kom` - Banco principal
  - `bungee` - Sistema de ajuda/bungee
  - `komtestes` - Banco de testes
- **Usuário root**: root
- **Senha root**: 123batata
- **Usuário alternativo**: kom
- **Senha do usuário kom**: 123batata
- **JDBC URLs**:
  - Principal: `jdbc:mysql://localhost:3306/kom?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true`
  - Bungee: `jdbc:mysql://localhost:3306/bungee?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true`
  - Testes: `jdbc:mysql://localhost:3306/komtestes?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true`

### Comandos Úteis

**Parar o MySQL:**
```bash
docker-compose stop
```

**Parar e remover o container:**
```bash
docker-compose down
```

**Parar e remover incluindo volumes (APAGA DADOS!):**
```bash
docker-compose down -v
```

**Reiniciar o MySQL:**
```bash
docker-compose restart
```

**Acessar o MySQL via linha de comando:**
```bash
docker-compose exec mysql mysql -uroot -p123batata kom
```

### Conectar via Cliente MySQL

Você pode usar qualquer cliente MySQL (MySQL Workbench, DBeaver, etc.) com as configurações acima.

### Backup do Banco de Dados

**Criar backup:**
```bash
docker-compose exec mysql mysqldump -uroot -p123batata kom > backup.sql
```

**Restaurar backup:**
```bash
docker-compose exec -T mysql mysql -uroot -p123batata kom < backup.sql
```

### Troubleshooting

**Porta 3306 já está em uso:**
Se você já tem um MySQL rodando localmente, pode mudar a porta no docker-compose.yml:
```yaml
ports:
  - "3307:3306"  # Muda para porta 3307
```
E então use a URL: `jdbc:mysql://localhost:3307/kom?autoReconnect=true`

**Resetar completamente o banco de dados:**
```bash
docker-compose down -v
docker-compose up -d
```
