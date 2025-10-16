package nativelevel.sisteminhas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.blackvein.quests.Quest;
import me.blackvein.quests.Quester;

import nativelevel.Custom.CustomItem;
import nativelevel.Custom.Items.BussolaMagica;
import nativelevel.KoM;
import nativelevel.Lang.LangMinecraft;
import nativelevel.utils.MetaUtils;

import nativelevel.utils.QuestsCompat; // GUGUZINHO <<< HELPER DE COMPATIBILIDADE

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 *
 * @author Ziden
 *
 */
public class QuestsIntegracao extends KomSystem {

    public static void abreInventarioQuests(Player p) {
        abreMenu(p);
    }

    public static void abreMenu(Player p) {
        Inventory i = Bukkit.createInventory(p, 9, "Bussola do KoM");
        i.setItem(2, MetaUtils.setItemNameAndLore(new ItemStack(Material.BOOKSHELF), ChatColor.GOLD + "Quests Possíveis", new String[]{"", ChatColor.GREEN + "Veja quais quests você pode fazer"}));
        i.setItem(4, MetaUtils.setItemNameAndLore(new ItemStack(Material.BOOK_AND_QUILL), ChatColor.GOLD + "Minhas Quests", new String[]{"", ChatColor.GREEN + "Veja as quests que você está fazendo"}));
        i.setItem(6, MetaUtils.setItemNameAndLore(new ItemStack(Material.COMPASS), ChatColor.GOLD + "Locais no Mapa", new String[]{"", ChatColor.GREEN + "Mostra locais do seu nivel pelo mapa"}));
        p.openInventory(i);
    }

    @EventHandler
    public void invClick(InventoryClickEvent ev) {
        if (ev.getInventory() != null && "Minhas Quests".equalsIgnoreCase(ev.getInventory().getName())) {
            Player p = (Player) ev.getWhoClicked();
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String clicado = ChatColor.stripColor(meta.getDisplayName());
                    Quest q = KoM.quests.getQuest(clicado);
                    Quester quester = KoM.quests.getQuester(p.getUniqueId());

                    // Compat: atualizar bússola para a quest
                    QuestsCompat.updateCompass(quester, q);

                    p.sendMessage(ChatColor.GREEN + "A bússola está apontando para a quest " + clicado);
                }
            }
        } else if (ev.getInventory() != null && "Bussola do KoM".equalsIgnoreCase(ev.getInventory().getName())) {
            Player p = (Player) ev.getWhoClicked();
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String clicado = ChatColor.stripColor(meta.getDisplayName());
                    if (clicado.equalsIgnoreCase("Quests Possíveis")) {
                        p.closeInventory();
                        listaQuests(p);
                    } else if (clicado.equalsIgnoreCase("Minhas Quests")) {
                        p.closeInventory();
                        mostraQuests(p);
                    } else if (clicado.equalsIgnoreCase("Locais no Mapa")) {
                        p.closeInventory();
                        CustomItem.getItem(BussolaMagica.class).onItemInteract(p);
                    }
                }
            }
        } else if (ev.getInventory() != null && "Quests Possiveis".equalsIgnoreCase(ev.getInventory().getName())) {
            Player p = (Player) ev.getWhoClicked();
            ev.setCancelled(true);
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String nomeQuest = ChatColor.stripColor(meta.getDisplayName());
                    Quest q = KoM.quests.getQuest(nomeQuest);

                    // Compat: tentar apontar para NPC ou bloco de início
                    Location npcLoc = QuestsCompat.getNpcLocation(q);
                    if (npcLoc != null) {
                        p.setCompassTarget(npcLoc);
                        p.sendMessage(ChatColor.GREEN + "Sua bússola aponta agora para a quest " + q.getName());
                    } else {
                        Location blockStart = QuestsCompat.getBlockStart(q);
                        if (blockStart != null) {
                            p.setCompassTarget(blockStart);
                            p.sendMessage(ChatColor.GREEN + "Sua bússola aponta agora para a quest " + q.getName());
                        } else {
                            p.sendMessage(ChatColor.GREEN + "Sua bússola não consegue localizar essa quest");
                        }
                    }
                }
            }
        }
    }

    public static void mostraQuests(Player p) {
        Inventory i = Bukkit.createInventory(p, 9, "Minhas Quests");
        Quester quester = KoM.quests.getQuester(p.getUniqueId());

        // Compat: lista de quests atuais
        List<Quest> atuais = QuestsCompat.getCurrentQuests(quester);
        if (atuais == null || atuais.isEmpty()) {
            p.sendMessage(ChatColor.RED + "Você não está em nenhuma quest");
            return;
        }

        for (Quest q : atuais) {
            ItemStack item = new ItemStack(Material.BOOK_AND_QUILL, 1);
            ItemMeta meta = item.getItemMeta();

            // Compat: objetivos atuais (legíveis)
            List<String> lore = QuestsCompat.getObjectives(quester, q);
            if (lore == null) lore = new ArrayList<>();

            meta.setDisplayName(ChatColor.GOLD + q.getName());
            lore.add(ChatColor.GREEN + "" + ChatColor.BOLD + "Clique para Apontar");
            meta.setLore(lore);
            item.setItemMeta(meta);
            i.addItem(item);
        }

        p.openInventory(i);
    }

    public static int XP_MOD = 50;

    public static void listaQuests(Player p) {

        Inventory i = Bukkit.createInventory(p, 9 * 5, "Quests Possiveis");

        Quester quester = KoM.quests.getQuester(p.getUniqueId());

        for (Quest q : KoM.quests.getQuests()) {
            try {
                // Compat: checar requisitos e se já completou
                boolean okReq = QuestsCompat.testRequirements(quester, q);
                boolean jaCompletou = QuestsCompat.getCompletedQuests(quester).contains(q.getName());
                if (!okReq || jaCompletou) continue;

                ItemStack icone = new ItemStack(Material.BOOK_AND_QUILL, 1);
                ItemMeta meta = icone.getItemMeta();

                meta.setDisplayName(ChatColor.AQUA + q.getName());
                List<String> lore = new ArrayList<>();

                int nivel = 0;

                // Compat: comandos da quest
                List<String> commands = QuestsCompat.getCommands(q);
                if (commands != null && !commands.isEmpty()) {
                    for (String com : commands) {
                        if (com.contains("darxp")) {
                            // esperado algo como: "darxp <jogador> <nivel>"
                            String[] parts = com.split("\\s+");
                            if (parts.length >= 3) {
                                try {
                                    nivel = Integer.parseInt(parts[2]);
                                } catch (NumberFormatException ignore) {}
                            }
                        }
                    }
                }

                int xp = XP.getExpPorAcao(nivel) * XP_MOD;

                // Compat: requisitos customizados (ex.: "Nivel KoM")
                Map<String, Map<String, Object>> customReq = QuestsCompat.getCustomRequirements(q);
                if (customReq != null && customReq.containsKey("Nivel KoM")) {
                    Map<String, Object> mapa = customReq.get("Nivel KoM");
                    if (mapa != null && mapa.get("Level") != null) {
                        try {
                            nivel = Integer.parseInt(String.valueOf(mapa.get("Level")));
                            lore.add(ChatColor.GREEN + "Nivel Minimo: " + ChatColor.YELLOW + nivel);
                        } catch (NumberFormatException ignore) {}
                    }
                }

                lore.add(ChatColor.GREEN + "XP: " + ChatColor.YELLOW + xp);
                if (nivel == 0) {
                    lore.add(ChatColor.RED + "[ Quest sem XP ]");
                }

                // Distância/NPC/bloco de início
                Location npcLoc = QuestsCompat.getNpcLocation(q);
                if (npcLoc != null) {
                    if ("dungeon".equalsIgnoreCase(npcLoc.getWorld().getName())) {
                        lore.add(ChatColor.GREEN + "Local: " + ChatColor.YELLOW + " Algum lugar macabro por aí.");
                    } else if (npcLoc.getWorld().getName().equalsIgnoreCase(p.getWorld().getName())) {
                        int distancia = (int) npcLoc.distance(p.getLocation());
                        lore.add(ChatColor.GREEN + "Distância: " + ChatColor.YELLOW + distancia + " blocos");
                        String npcName = QuestsCompat.getNpcName(q);
                        if (npcName != null) {
                            lore.add(ChatColor.GREEN + "NPC: " + ChatColor.YELLOW + npcName);
                        }
                    } else {
                        lore.add(ChatColor.GREEN + "NPC não foi encontrado.");
                    }
                } else {
                    Location blockStart = QuestsCompat.getBlockStart(q);
                    if (blockStart != null) {
                        if ("dungeon".equalsIgnoreCase(blockStart.getWorld().getName())) {
                            lore.add(ChatColor.GREEN + "Local: " + ChatColor.YELLOW + " Algum lugar macabro por aí.");
                        } else if (blockStart.getWorld().getName().equalsIgnoreCase(p.getWorld().getName())) {
                            try {
                                int distancia = (int) blockStart.distance(p.getLocation());
                                lore.add(ChatColor.GREEN + "Distância: " + ChatColor.YELLOW + distancia + " blocos");
                            } catch (Throwable t) {
                                t.printStackTrace();
                            }
                        } else {
                            lore.add(ChatColor.GREEN + "Bloco não foi encontrado.");
                        }
                        lore.add(ChatColor.GREEN + "Bloco de Início: " + ChatColor.YELLOW + LangMinecraft.get().get(new ItemStack(blockStart.getBlock().getType())));
                    }
                }

                lore.add(ChatColor.YELLOW + "" + ChatColor.BOLD + "Clique para Apontar na Bussola");

                meta.setLore(lore);
                icone.setItemMeta(meta);
                i.addItem(icone);

            } catch (Throwable e) {
                e.printStackTrace();
            }
        }

        p.openInventory(i);
        p.sendMessage(ChatColor.GREEN + "Você está vendo as quests que pode fazer.");
    }
}
