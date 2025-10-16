package nativelevel.utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * GUGUZINHO — Helper de compatibilidade com o plugin Quests (Blackvein),
 * escrito para ser tolerante a mudanças de API entre versões.
 *
 * Todas as funções são "no-crash": falhou? retorna null/coleção vazia.
 * Alvos cobertos: ver QuestsIntegracao.
 */
public final class QuestsCompat {

    private QuestsCompat() {}

    /* ============================== Infra/reflection ============================== */

    private static final Map<String, Field> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    private static <T> T safeCast(Object o, Class<T> type) {
        return type.isInstance(o) ? (T) o : null;
    }

    private static String key(Class<?> c, String name) {
        return c.getName() + "#" + name;
    }

    private static Field findField(Class<?> c, String... names) {
        for (String n : names) {
            String k = key(c, n);
            Field cached = FIELD_CACHE.get(k);
            if (cached != null) return cached;

            Class<?> cur = c;
            while (cur != null) {
                try {
                    Field f = cur.getDeclaredField(n);
                    f.setAccessible(true);
                    FIELD_CACHE.put(k, f);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    cur = cur.getSuperclass();
                }
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> c, String name, Class<?>... params) {
        String k = key(c, name) + Arrays.toString(params);
        Method cached = METHOD_CACHE.get(k);
        if (cached != null) return cached;

        Class<?> cur = c;
        while (cur != null) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                METHOD_CACHE.put(k, m);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findAnyMethod(Class<?> c, String... names) {
        for (String n : names) {
            // tenta por nome + qualquer assinatura (primeiro que aparecer)
            Class<?> cur = c;
            while (cur != null) {
                for (Method m : cur.getDeclaredMethods()) {
                    if (m.getName().equals(n)) {
                        m.setAccessible(true);
                        METHOD_CACHE.put(key(c, n) + Arrays.toString(m.getParameterTypes()), m);
                        return m;
                    }
                }
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Object getField(Object target, String... names) {
        if (target == null) return null;
        Field f = findField(target.getClass(), names);
        if (f == null) return null;
        try { return f.get(target); } catch (Throwable t) { return null; }
    }

    private static Object call(Object target, String name, Object... args) {
        if (target == null) return null;
        Method best = resolveBestMethod(target.getClass(), name, args);
        if (best == null) return null;
        try { return best.invoke(target, args); } catch (Throwable t) { return null; }
    }

    private static Method resolveBestMethod(Class<?> c, String name, Object[] args) {
        // tenta por assinatura exata
        Class<?>[] types = Arrays.stream(args).map(a -> a == null ? Object.class : a.getClass()).toArray(Class<?>[]::new);
        Method exact = findMethod(c, name, types);
        if (exact != null) return exact;

        // tenta por nome e número de parâmetros compatível
        Method candidate = null;
        Class<?> cur = c;
        outer:
        while (cur != null) {
            for (Method m : cur.getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length != args.length) continue;
                boolean ok = true;
                for (int i = 0; i < ps.length; i++) {
                    if (args[i] == null) continue;
                    if (!wrap(ps[i]).isAssignableFrom(args[i].getClass())) {
                        ok = false; break;
                    }
                }
                if (ok) { candidate = m; break outer; }
            }
            cur = cur.getSuperclass();
        }
        if (candidate != null) candidate.setAccessible(true);
        return candidate;
    }

    private static Class<?> wrap(Class<?> c) {
        if (!c.isPrimitive()) return c;
        if (c == int.class) return Integer.class;
        if (c == long.class) return Long.class;
        if (c == boolean.class) return Boolean.class;
        if (c == double.class) return Double.class;
        if (c == float.class) return Float.class;
        if (c == short.class) return Short.class;
        if (c == byte.class) return Byte.class;
        if (c == char.class) return Character.class;
        return c;
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> asList(Object o) {
        if (o == null) return Collections.emptyList();
        if (o instanceof List) return (List<T>) o;
        if (o instanceof Collection) return new ArrayList<>((Collection<T>) o);
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    private static <K,V> Map<K,V> asMap(Object o) {
        if (o == null) return Collections.emptyMap();
        if (o instanceof Map) return (Map<K,V>) o;
        return Collections.emptyMap();
    }

    private static Integer asInt(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o == null ? null : Integer.parseInt(String.valueOf(o)); } catch (Exception e){ return null; }
    }

    private static Location parseLocationLoose(Object o) {
        if (o instanceof Location) return (Location) o;
        if (o == null) return null;
        String s = String.valueOf(o).trim();
        // formatos aceitos: world,x,y,z[,yaw,pitch]
        String[] p = s.split("[,;\\s]+");
        if (p.length >= 4) {
            World w = Bukkit.getWorld(p[0]);
            if (w == null) return null;
            try {
                double x = Double.parseDouble(p[1]);
                double y = Double.parseDouble(p[2]);
                double z = Double.parseDouble(p[3]);
                float yaw = p.length >= 5 ? Float.parseFloat(p[4]) : 0f;
                float pitch = p.length >= 6 ? Float.parseFloat(p[5]) : 0f;
                Location loc = new Location(w, x, y, z, yaw, pitch);
                return loc;
            } catch (Exception ignored) {}
        }
        return null;
    }

    /* ============================== Citizens (reflexo) ============================== */

    private static boolean citizensLoaded() {
        try {
            return Bukkit.getPluginManager().getPlugin("Citizens") != null &&
                   Bukkit.getPluginManager().getPlugin("Citizens").isEnabled();
        } catch (Throwable t) { return false; }
    }

    private static Location getNpcLocationById(int id) {
        if (!citizensLoaded()) return null;
        try {
            // CitizensAPI.getNPCRegistry().getById(id).getStoredLocation()
            Class<?> api = Class.forName("net.citizensnpcs.api.CitizensAPI");
            Method getRegistry = api.getMethod("getNPCRegistry");
            Object reg = getRegistry.invoke(null);
            Method getById = reg.getClass().getMethod("getById", int.class);
            Object npc = getById.invoke(reg, id);
            if (npc == null) return null;
            // tentar storedLocation > entity.location
            try {
                Method getStored = npc.getClass().getMethod("getStoredLocation");
                Object loc = getStored.invoke(npc);
                return safeCast(loc, Location.class);
            } catch (NoSuchMethodException ignore) {}
            try {
                Method getEntity = npc.getClass().getMethod("getEntity");
                Object ent = getEntity.invoke(npc);
                if (ent != null) {
                    Method getLoc = ent.getClass().getMethod("getLocation");
                    Object loc = getLoc.invoke(ent);
                    return safeCast(loc, Location.class);
                }
            } catch (NoSuchMethodException ignore) {}
            return null;
        } catch (Throwable t) { return null; }
    }

    private static String getNpcNameById(int id) {
        if (!citizensLoaded()) return null;
        try {
            Class<?> api = Class.forName("net.citizensnpcs.api.CitizensAPI");
            Method getRegistry = api.getMethod("getNPCRegistry");
            Object reg = getRegistry.invoke(null);
            Method getById = reg.getClass().getMethod("getById", int.class);
            Object npc = getById.invoke(reg, id);
            if (npc == null) return null;
            try {
                Method getName = npc.getClass().getMethod("getName");
                Object name = getName.invoke(npc);
                return name == null ? null : String.valueOf(name);
            } catch (NoSuchMethodException ignore) {}
            return null;
        } catch (Throwable t) { return null; }
    }

    /* ============================== Public API usado por QuestsIntegracao ============================== */

    /** Atualiza a bússola do jogador (via Quester) apontando para NPC ou bloco de início da quest. */
    public static void updateCompass(Object quester, Object quest) {
        try {
            Player p = getPlayerFromQuester(quester);
            if (p == null || quest == null) return;

            Location loc = getNpcLocation(quest);
            if (loc == null) loc = getBlockStart(quest);
            if (loc != null) p.setCompassTarget(loc);
        } catch (Throwable ignored) {}
    }

    /** Tenta obter a location do NPC de início da quest. */
    public static Location getNpcLocation(Object quest) {
        if (quest == null) return null;

        // 1) campo/prop "npcStart" -> id
        Object npcStart = getField(quest, "npcStart", "NPCStart", "startNpc", "startNPC", "starterNpc", "starterNPC");
        Integer id = asInt(npcStart);
        if (id != null) {
            Location loc = getNpcLocationById(id);
            if (loc != null) return loc;
        }

        // 2) campos que possam já guardar Location
        Object loc = getField(quest, "npcLocation", "startNpcLocation", "starterNpcLocation");
        Location l = safeCast(loc, Location.class);
        if (l != null) return l;

        // 3) string serializada
        l = parseLocationLoose(loc);
        if (l != null) return l;

        // 4) métodos getNpcStart(), getNPCStart()
        Object idObj = call(quest, "getNpcStart");
        if (idObj == null) idObj = call(quest, "getNPCStart");
        Integer mid = asInt(idObj);
        if (mid != null) return getNpcLocationById(mid);

        // 5) métodos getStarterNPC(), getStartNPC()
        Object idObj2 = call(quest, "getStarterNPC");
        if (idObj2 == null) idObj2 = call(quest, "getStartNPC");
        Integer mid2 = asInt(idObj2);
        if (mid2 != null) return getNpcLocationById(mid2);

        return null;
    }

    /** Nome do NPC de início (se Citizens presente). */
    public static String getNpcName(Object quest) {
        if (quest == null) return null;
        Object npcStart = getField(quest, "npcStart", "NPCStart", "startNpc", "startNPC", "starterNpc", "starterNPC");
        Integer id = asInt(npcStart);
        if (id == null) {
            Object idObj = call(quest, "getNpcStart");
            if (idObj == null) idObj = call(quest, "getNPCStart");
            id = asInt(idObj);
        }
        if (id == null) {
            Object idObj2 = call(quest, "getStarterNPC");
            if (idObj2 == null) idObj2 = call(quest, "getStartNPC");
            id = asInt(idObj2);
        }
        return id == null ? null : getNpcNameById(id);
    }

    /** Tenta obter o bloco/local de início da quest (quando não há NPC). */
    public static Location getBlockStart(Object quest) {
        if (quest == null) return null;

        // Campos comuns
        Object loc = getField(quest, "blockStart", "startBlock", "startLocation", "locationStart", "startPoint");
        Location l = safeCast(loc, Location.class);
        if (l != null) return l;

        // String serializada
        l = parseLocationLoose(loc);
        if (l != null) return l;

        // Métodos
        Object viaMethod = call(quest, "getBlockStart");
        if (viaMethod == null) viaMethod = call(quest, "getStartBlock");
        if (viaMethod == null) viaMethod = call(quest, "getStartLocation");
        if (viaMethod == null) viaMethod = call(quest, "getLocationStart");
        l = safeCast(viaMethod, Location.class);
        if (l != null) return l;
        return parseLocationLoose(viaMethod);
    }

    /** Lista de quests atuais do jogador. */
    @SuppressWarnings("unchecked")
    public static <Q> List<Q> getCurrentQuests(Object quester) {
        if (quester == null) return Collections.emptyList();

        Object list = call(quester, "getCurrentQuests"); // assinatura nova
        if (list instanceof Collection) return new ArrayList<>((Collection<Q>) list);

        // versões antigas guardavam Map<Quest, Integer stage> ou Set<Quest>
        Object asMap = getField(quester, "currentQuests", "quests", "activeQuests");
        if (asMap instanceof Map) return new ArrayList<>(((Map<Q, ?>) asMap).keySet());
        if (asMap instanceof Collection) return new ArrayList<>((Collection<Q>) asMap);

        // método mapa
        Object map = call(quester, "getQuests");
        if (map instanceof Map) return new ArrayList<>(((Map<Q, ?>) map).keySet());
        if (map instanceof Collection) return new ArrayList<>((Collection<Q>) map);

        return Collections.emptyList();
    }

    /** Objetivos/descrições legíveis da etapa atual dessa quest. */
    public static List<String> getObjectives(Object quester, Object quest) {
        if (quester == null || quest == null) return Collections.emptyList();

        // APIs conhecidas
        Object res = call(quester, "getObjectivesReal", quest, false);
        if (!(res instanceof List)) res = call(quester, "getObjectives", quest, false);
        if (res instanceof List) return strings((List<?>) res);

        // Fallback: current stage -> tentar descrever algo
        Object stage = call(quester, "getCurrentStage", quest);
        if (stage != null) {
            List<String> out = new ArrayList<>();
            // tenta "getDescription()" ou "getObjective()" do stage
            Object desc = call(stage, "getDescription");
            if (desc == null) desc = call(stage, "getObjective");
            if (desc != null) out.add(String.valueOf(desc));

            // tenta listas comuns (break/place/kill/fish/craft)
            addAllAsLines(out, call(stage, "getBlocksToBreak"));
            addAllAsLines(out, call(stage, "getBlocksToPlace"));
            addAllAsLines(out, call(stage, "getItemsToDeliver"));
            addAllAsLines(out, call(stage, "getMobsToKill"));
            addAllAsLines(out, call(stage, "getLocationsToReach"));
            addAllAsLines(out, call(stage, "getCustomObjectives"));
            if (!out.isEmpty()) return out;
        }

        // Ultimo fallback: nome da quest
        Object name = call(quest, "getName");
        return Collections.singletonList("Progredir em: " + (name == null ? "Quest" : String.valueOf(name)));
    }

    /** Testa requisitos da quest para o jogador. */
    public static boolean testRequirements(Object quester, Object quest) {
        if (quester == null || quest == null) return false;

        Object ok = call(quest, "testRequirements", quester);
        if (ok instanceof Boolean) return (Boolean) ok;

        ok = call(quest, "hasRequirements", quester);
        if (ok instanceof Boolean) return (Boolean) ok;

        // tentativa leve: se houver objeto Requirements
        Object req = call(quest, "getRequirements");
        if (req == null) req = getField(quest, "requirements", "questRequirements");
        if (req != null) {
            // algumas versões têm "test(Quester)" dentro do requirements
            Object pass = call(req, "test", quester);
            if (pass instanceof Boolean) return (Boolean) pass;
            // sem método: assume true (deixar Quests bloquear se não puder)
            return true;
        }

        // se não achou nada, assume true pra não bloquear UI
        return true;
    }

    /** Lista de nomes de quests já completadas. */
    public static List<String> getCompletedQuests(Object quester) {
        if (quester == null) return Collections.emptyList();

        Object r = call(quester, "getCompletedQuests");
        if (r instanceof Collection) return strings((Collection<?>) r);

        Object f = getField(quester, "completedQuests", "doneQuests");
        if (f instanceof Collection) return strings((Collection<?>) f);

        return Collections.emptyList();
    }

    /** Comandos associados à quest (geral/estágios/recompensas). */
    public static List<String> getCommands(Object quest) {
        if (quest == null) return Collections.emptyList();
        LinkedHashSet<String> acc = new LinkedHashSet<>();

        // 1) diretos
        Object cmds = call(quest, "getCommands");
        if (!(cmds instanceof Collection)) cmds = getField(quest, "commands");
        acc.addAll(strings(asList(cmds)));

        // 2) nas recompensas
        Object rewards = call(quest, "getRewards");
        if (rewards != null) {
            Object rwCmds = call(rewards, "getCommands");
            if (rwCmds == null) rwCmds = getField(rewards, "commands");
            acc.addAll(strings(asList(rwCmds)));
        }

        // 3) em estágios
        // tentar getStages() (lista) ou getStage(int) + stageCount
        Object stages = call(quest, "getStages");
        if (stages instanceof Collection) {
            for (Object st : (Collection<?>) stages) {
                Object sc = call(st, "getCommands");
                if (sc == null) sc = getField(st, "commands");
                acc.addAll(strings(asList(sc)));
            }
        } else {
            Integer count = asInt(call(quest, "getStageCount"));
            if (count == null) count = asInt(getField(quest, "stageCount"));
            if (count != null && count > 0) {
                for (int i = 0; i < count; i++) {
                    Object st = call(quest, "getStage", i);
                    if (st == null) continue;
                    Object sc = call(st, "getCommands");
                    if (sc == null) sc = getField(st, "commands");
                    acc.addAll(strings(asList(sc)));
                }
            }
        }

        return new ArrayList<>(acc);
    }

    /**
     * Custom Requirements: retorna um mapa simples como esperado pelo teu código:
     * Map<NomeRequirement, Map<String,Object>> — se não houver, retorna vazio.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Map<String, Object>> getCustomRequirements(Object quest) {
        if (quest == null) return Collections.emptyMap();

        // Quests costuma: quest.getRequirements().getCustomRequirements() // lista de objetos com name + data
        Object req = call(quest, "getRequirements");
        if (req == null) req = getField(quest, "requirements", "questRequirements");
        if (req == null) return Collections.emptyMap();

        // tentar método direto
        Object customs = call(req, "getCustomRequirements");
        if (customs instanceof Map) {
            // algumas versões já entregam Map<String, Map<String, Object>>
            return (Map<String, Map<String, Object>>) customs;
        }

        Map<String, Map<String, Object>> out = new LinkedHashMap<>();

        // lista de CustomRequirement (com getName() e getData())
        if (customs instanceof Collection) {
            for (Object cr : (Collection<?>) customs) {
                String name = String.valueOf(call(cr, "getName"));
                Object data = call(cr, "getData");
                Map<String, Object> dataMap = asMap(data);
                if (name != null && !name.isEmpty()) out.put(name, new LinkedHashMap<>(dataMap));
            }
            return out;
        }

        // campos possíveis
        Object cf = getField(req, "customRequirements", "requirementsCustom", "customs");
        if (cf instanceof Map) {
            return (Map<String, Map<String, Object>>) cf;
        }
        if (cf instanceof Collection) {
            for (Object cr : (Collection<?>) cf) {
                String name = String.valueOf(call(cr, "getName"));
                Object data = call(cr, "getData");
                Map<String, Object> dataMap = asMap(data);
                if (name != null && !name.isEmpty()) out.put(name, new LinkedHashMap<>(dataMap));
            }
        }

        return out;
    }

    /* ============================== Helpers específicos ============================== */

    private static Player getPlayerFromQuester(Object quester) {
        if (quester == null) return null;

        // Quester.getPlayer()
        Object p = call(quester, "getPlayer");
        if (p instanceof Player) return (Player) p;

        // via UUID
        Object uuid = call(quester, "getUUID");
        if (uuid == null) uuid = getField(quester, "uuid", "playerUUID");
        if (uuid != null) {
            try {
                return Bukkit.getPlayer(java.util.UUID.fromString(String.valueOf(uuid)));
            } catch (IllegalArgumentException ignored) {}
        }

        // via name
        Object name = call(quester, "getName");
        if (name == null) name = getField(quester, "name");
        if (name != null) return Bukkit.getPlayerExact(String.valueOf(name));

        return null;
    }

    private static List<String> strings(Collection<?> any) {
        if (any == null) return Collections.emptyList();
        ArrayList<String> r = new ArrayList<>(any.size());
        for (Object o : any) {
            if (o == null) continue;
            String s = String.valueOf(o);
            if (!s.isEmpty()) r.add(s);
        }
        return r;
    }

    private static void addAllAsLines(List<String> out, Object maybeCollection) {
        if (!(maybeCollection instanceof Collection)) return;
        for (Object o : (Collection<?>) maybeCollection) {
            if (o == null) continue;
            out.add(String.valueOf(o));
        }
    }
}
