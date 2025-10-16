
# KnightsOfMinecraft (KoM) - Build & Deploy Guide

Este README descreve passo-a-passo como compilar o plugin KoM e subir um servidor Spigot/Paper (Minecraft 1.12.x) usando o código deste repositório. Cobre requisitos, configuração MySQL, opções de build e deploy.

## Resumo rápido
- Projeto: plugin Java para Spigot/Paper chamado KoM (KnightsOfMinecraft), NMS v1_12_R1 (1.12.x).
- Banco: MySQL (o código usa JDBC). String de conexão padrão: `jdbc:mysql://localhost:3306/kom?autoReconnect=true`.
- Usuário padrão no código: `root` (hardcoded). Senha lida de `ConfigKom.yml` em `database.pass` (default `123batata`).
- O plugin cria suas próprias tabelas automaticamente ao iniciar.

## Pré-requisitos
- Java JDK 8 (recomendado para Spigot 1.12).
- Spigot ou Paper 1.12.x (ex.: 1.12.2) server.
- MySQL/MariaDB acessível (local ou remoto).
- MySQL Connector/J (mysql-connector-java) para adicionar ao classpath do plugin (shaded) ou colocar no lib do servidor.
- Ferramenta de build (opcional): Maven ou Gradle, ou `javac`/`jar` manual.

---

## 1) Preparar MySQL
1. Instale MySQL ou use um servidor existente.
2. Crie o banco e um usuário (recomendado):

```sql
CREATE DATABASE kom CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'komuser'@'localhost' IDENTIFIED BY 'sua_senha_segura';
GRANT ALL PRIVILEGES ON kom.* TO 'komuser'@'localhost';
FLUSH PRIVILEGES;
```

Observação: o código por padrão conecta como `root` e senha em `ConfigKom.yml`. Se quiser usar `komuser`, será necessário alterar o código para trocar o usuário hardcoded (veja seção "Ajustar credenciais").

---

## 2) Ajustar credenciais / opções
- Ao iniciar pela primeira vez, o plugin criará `ConfigKom.yml` na pasta do plugin (no servidor). Ele define por padrão `database.name = kom` e `database.pass = 123batata` se vazio.
- O código atual usa `DriverManager.getConnection(connStr, "root", KoM.camila)` (usuário `root` hardcoded). Opções:
	- Rápida (sem recompilar): crie um usuário MySQL `root` com a senha que você colocar em `database.pass` (não recomendado por segurança).
	- Recomendada: alterar o código para ler `database.user` e `database.host` do `ConfigKom.yml` e recompilar (posso gerar o patch).

---

## 3) Dependências do servidor (plugins)
- `SimpleClans` (declarado em `plugin.yml`) — instale se quiser a integração com clans.
- Integrações opcionais encontradas no código: MythicMobs, WorldEdit, WorldGuard, Quests, PhatLoots, entre outros. O servidor inicia sem muitas dessas integrações, mas funcionalidades podem ficar limitadas.

---

## 4) Build do plugin
O repositório não inclui um `pom.xml` ou `build.gradle`. Abaixo três maneiras de compilar.

### Opção A — Build manual (javac + jar)
1. Gere uma pasta de classes e compile todo o código:

```bash
# estando na raiz do projeto
mkdir -p build/classes
find . -name "*.java" > sources.txt
# Ajuste o classpath para apontar para spigot/paper e dependências (ex.: spigot.jar e mysql-connector-java.jar)
javac -source 1.8 -target 1.8 -cp "/path/to/spigot.jar:/path/to/mysql-connector-java.jar" -d build/classes @sources.txt
# Empacote em JAR
jar cf Kom.jar -C build/classes .
# Copie o Kom.jar para plugins/ do servidor
cp Kom.jar /path/to/spigot-server/plugins/
```

Observação: compilar manualmente pode ser complexo por depender de classes NMS e bibliotecas externas. Recomenda-se usar Maven/Gradle.

### Opção B — Usando Maven (recomendado)
1. Crie um `pom.xml` que declare `spigot-api` (scope provided) e `mysql-connector-java`. Use `maven-shade-plugin` para empacotar o connector no JAR.
2. Executar:

```bash
mvn clean package
cp target/kom-1.0-SNAPSHOT.jar /path/to/spigot-server/plugins/
```

Se quiser, posso gerar um `pom.xml` pronto (com `shade`) para este projeto.

### Opção C — Usando Gradle
- Criar um `build.gradle` com o plugin `shadow` e rodar `gradle shadowJar`.

---

## 5) Incluir MySQL Connector/J
- Shade: se você embutir o driver no JAR via Shade/Shadow, não precisa fazer nada mais.
- Sem Shade: coloque `mysql-connector-java-x.y.z.jar` em `lib/` do servidor ou em `plugins/` (alguns hosts permitem). Se a JVM não encontrar `com.mysql.jdbc.Driver`, o plugin vai falhar com erro de class not found.

---

## 6) Deploy e primeira execução
1. Coloque `Kom.jar` em `plugins/` do Spigot/Paper.
2. Inicie o servidor. O plugin criará `plugins/Kom/ConfigKom.yml` (ou similar).
3. Pare o servidor e edite `ConfigKom.yml` para ajustar `database.name` e `database.pass` (se optar por não recompilar). Exemplo mínimo:

```yaml
database:
	name: kom
	pass: '123batata'
```

4. Se alterou o código para usar outro usuário, coloque a senha correspondente.
5. Inicie o servidor novamente e cheque os logs: o plugin irá tentar conectar e criar tabelas automaticamente.

---

## 7) Logs e erros comuns
- "[KoMLevel] nao achei a lib" → driver JDBC (mysql-connector-java) não encontrado.
- Erro SQL "Access denied" → usuário/senha/host incorretos.
- Se o plugin entrar em `safeMode` ou o servidor reiniciar, verifique `logs/latest.log` para o stacktrace.

---

## 8) Recomendações (opcional e seguro)
- Alterar o código para ler `database.user`, `database.host` e `database.port` de `ConfigKom.yml` (evitar `root` hardcoded).
- Criar um `pom.xml` com `maven-shade-plugin` para build reprodutível.
- Adicionar documentação de `ConfigKom.yml` com as novas chaves.

---

## Exemplos rápidos de comandos MySQL
```sql
CREATE DATABASE kom CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'komuser'@'%' IDENTIFIED BY 'SENHA_FORTE';
GRANT ALL PRIVILEGES ON kom.* TO 'komuser'@'%';
FLUSH PRIVILEGES;
```

## Próximos passos que posso fazer por você
- Gerar um `pom.xml` com `maven-shade-plugin` para compilar e embutir o MySQL driver.
- Aplicar patch no código para ler `database.user/host/port` de `ConfigKom.yml` e usar essas credenciais ao conectar (mais seguro).
- Gerar um README mais enxuto ou scripts de deploy.

Diga qual opção prefere que eu faça a seguir (gerar `pom.xml`, aplicar patch nas credenciais ou só um README mais curto).
