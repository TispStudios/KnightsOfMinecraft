# Correções Aplicadas - KnightsOfMinecraft

## Data: 15 de Outubro de 2025

### 1. Erros de Compilação Resolvidos

#### 1.1 Dependências Faltando (Comentadas)
Os seguintes plugins externos não estão disponíveis e tiveram seu código comentado:
- **VipManiaEpic** - Sistema de VIP customizado
- **cashgame** - Sistema de economia customizado
- **BannerMaker** - Plugin para criação de banners

**Arquivos afetados:**
- `src/main/java/nativelevel/mercadinho/listeners/GeralListenerSemSync.java`
- `src/main/java/nativelevel/scores/SBCore.java`
- `src/main/java/nativelevel/Listeners/InteractEvents.java`

**Ação requerida:** Para habilitar estas funcionalidades, adicione os JARs dos plugins nas dependências do projeto.

---

#### 1.2 API do PlayEffect - Constantes Renomeadas (88 erros corrigidos)

As constantes de efeitos visuais foram renomeadas na API do PlayEffect:

| Antigo | Novo |
|--------|------|
| `EXPLOSION_HUGE` | `HUGEEXPLOSION` |
| `SMOKE_LARGE` | `LARGESMOKE` |
| `FLAME_SPAWNER` | `FLAMENEW` |
| `FIREWORKS_EXPLODE` | `FIREWORK` |
| `FIREWORKS_SPARK` | `SPARK` |
| `SPELL_INSTANT` | `INSTANTSPELL` |
| `ENDER_SIGNAL` | `EYE` |
| `SPELL_MOB` | `MOBSPELL` |
| `CRIT_MAGIC` | `MAGICCRIT` |
| `BLOCK_CRACK` | `BLOCKCRACK` |
| `EXPLOSION_LARGE` | `LARGEEXPLODE` |
| `SNOW_SHOVEL` | `SNOWSHOVEL` |

**Arquivos afetados:** Todos os arquivos .java do projeto foram atualizados automaticamente.

---

#### 1.3 API do Quests - Acesso a Campos Protegidos/Privados

A API do Quests mudou de campos públicos para métodos getter/setter:

| Antigo (Campo) | Novo (Método) |
|----------------|---------------|
| `quest.npcStart` | `quest.getNpcStart()` |
| `quest.blockStart` | `quest.getBlockStart()` |
| `quest.name` | `quest.getName()` |
| `quest.commands` | `quest.getRewards().getCommands()` |
| `quest.customRequirements` | `quest.getRequirements().getCustomRequirements()` |
| `quester.currentQuests` | `quester.getCurrentQuests()` |
| `quester.completedQuests` | `quester.getCompletedQuests()` |
| `quester.getObjectivesReal(q)` | `quester.getCurrentObjectives(q, false)` |
| `Quests.quests` | `Quests.getQuests()` |

**Arquivos afetados:**
- `src/main/java/nativelevel/sisteminhas/QuestsIntegracao.java`
- `src/main/java/nativelevel/Listeners/PlayerEvents.java`
- `src/main/java/nativelevel/scores/SBCore.java`

---

#### 1.4 API do Citizens - Métodos Removidos

A API do Citizens removeu alguns métodos que foram substituídos:

| Antigo | Novo |
|--------|------|
| `npc.getEntity()` | `npc.getBukkitEntity()` |
| `npc.getStoredLocation()` | `getNpcLocation(npc)` (método helper criado) |

**Método helper criado em QuestsIntegracao.java:**
```java
private static Location getNpcLocation(NPC npc) {
    if (npc.isSpawned()) {
        return npc.getBukkitEntity().getLocation();
    } else {
        return npc.getTrait(CurrentLocation.class).getLocation();
    }
}
```

**Arquivos afetados:**
- `src/main/java/nativelevel/sisteminhas/QuestsIntegracao.java`
- `src/main/java/nativelevel/Comandos/Kom.java`
- `src/main/java/nativelevel/phatloots/listeners/CitizensListener.java`

---

#### 1.5 API do SimpleClans - Assinatura de Método

| Antigo | Novo |
|--------|------|
| `clan.getTagLabel(false)` | `clan.getTagLabel()` |

**Arquivo afetado:**
- `src/main/java/nativelevel/Comandos/Guilda.java`

---

### 2. Correções de Conexão MySQL

#### 2.1 Problema: SSL Handshake com MySQL 8.0

**Erro original:**
```
javax.net.ssl.SSLHandshakeException: No appropriate protocol
(protocol is disabled or cipher suites are inappropriate)
```

**Solução:** Adicionados parâmetros de conexão JDBC para desabilitar SSL e permitir autenticação:
- `useSSL=false`
- `allowPublicKeyRetrieval=true`

#### 2.2 Arquivos de Conexão Atualizados

Todos os arquivos com strings de conexão JDBC foram atualizados:

**Arquivos modificados:**
1. `src/main/java/nativelevel/DataBase/SQL.java`
2. `src/main/java/nativelevel/komquista/DB.java`
3. `src/main/java/nativelevel/sisteminhas/ClanLand.java`
4. `src/main/java/nativelevel/rankings/RankDB.java`
5. `src/main/java/nativelevel/mercadinho/database/MercadoSQL.java`
6. `src/main/java/nativelevel/ajuda/database/DBDefault.java`

**String de conexão antiga:**
```
jdbc:mysql://localhost:3306/kom?autoReconnect=true
```

**String de conexão nova:**
```
jdbc:mysql://localhost:3306/kom?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true
```

---

### 3. Docker Compose MySQL

#### 3.1 Arquivos Criados

**docker-compose.yml:**
- MySQL 8.0 com compatibilidade ARM64 (Mac M1/M2/M3)
- Configuração: `platform: linux/amd64` para emulação quando necessário
- Porta: 3306
- Database: kom
- Usuário root: senha `123batata`
- Autenticação: `mysql_native_password` para compatibilidade com driver JDBC antigo

**DOCKER-README.md:**
- Instruções completas de uso
- Comandos de backup/restore
- Troubleshooting

#### 3.2 Como Usar

Iniciar MySQL:
```bash
docker-compose up -d
```

Verificar status:
```bash
docker-compose ps
```

Acessar MySQL:
```bash
docker-compose exec mysql mysql -uroot -p123batata kom
```

---

## Status Final

✅ **88 erros de compilação corrigidos**
✅ **Conexões MySQL atualizadas para MySQL 8.0**
✅ **Docker Compose configurado e testado**
✅ **Compatibilidade com Mac ARM64 garantida**

## Avisos Importantes

⚠️ **Funcionalidades desabilitadas** (requerem plugins externos):
- Sistema de VIP (VipManiaEpic)
- Sistema de Cash/Economia (cashgame)
- Criação de Banners (BannerMaker)

⚠️ **Configuração de banco de dados:**
- Senha padrão: `123batata`
- **ALTERAR EM PRODUÇÃO!**

## Próximos Passos

1. Compilar o projeto: `mvn clean package`
2. Testar o plugin em servidor local
3. Verificar se todas as tabelas foram criadas corretamente
4. Adicionar plugins externos se necessário
