package nativelevel.sisteminhas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.blackvein.quests.Quest;
import me.blackvein.quests.Quester;
// FIXME: ignoreLockedQuests field removed from Quests API
// import static me.blackvein.quests.Quests.ignoreLockedQuests;
import nativelevel.Custom.CustomItem;
import nativelevel.Custom.Items.BussolaMagica;
import nativelevel.KoM;
import nativelevel.Lang.LangMinecraft;
import nativelevel.utils.MetaUtils;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.trait.CurrentLocation;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 *
 * @author Ziden
 *
 */
public class QuestsIntegracao extends KomSystem {

    // FIXME: Helper method to replace removed getStoredLocation() from Citizens API
    private static Location getNpcLocation(NPC npc) {
        if (npc.isSpawned()) {
            return npc.getBukkitEntity().getLocation();
        } else {
            return npc.getTrait(CurrentLocation.class).getLocation();
        }
    }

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
        if (ev.getInventory() != null && ev.getInventory().getName().equalsIgnoreCase("Minhas Quests")) {
            Player p = (Player) ev.getWhoClicked();
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta.getDisplayName() != null) {
                    String clicado = ChatColor.stripColor(meta.getDisplayName());
                    Quest q = KoM.quests.getQuest(clicado);
                    Quester quester = KoM.quests.getQuester(p.getUniqueId());
                    q.updateCompass(quester, quester.getCurrentStage(q));
                    p.sendMessage(ChatColor.GREEN + "A bussola está apontando para quest " + clicado);
                }
            }
        } else if (ev.getInventory() != null && ev.getInventory().getName().equalsIgnoreCase("Bussola do KoM")) {
            Player p = (Player) ev.getWhoClicked();
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta.getDisplayName() != null) {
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
        } else if (ev.getInventory() != null && ev.getInventory().getName().equalsIgnoreCase("Quests Possiveis")) {
            Player p = (Player) ev.getWhoClicked();
            ev.setCancelled(true);
            if (ev.getCurrentItem() != null && ev.getCurrentItem().getType() != Material.AIR) {
                ItemMeta meta = ev.getCurrentItem().getItemMeta();
                if (meta.getDisplayName() != null) {
                    String nomeQuest = ChatColor.stripColor(meta.getDisplayName());
                    Quest q = KoM.quests.getQuest(nomeQuest);
                    // FIXME: Using public API instead of protected fields
                    if (q.getNpcStart() != null) {
                        p.setCompassTarget(getNpcLocation(q.getNpcStart()));
                        p.sendMessage(ChatColor.GREEN + "Sua bussola aponta agora para a quest " + q.getName());
                    } else {
                        if (q.getBlockStart() != null) {
                            p.setCompassTarget(q.getBlockStart());
                            p.sendMessage(ChatColor.GREEN + "Sua bussola aponta agora para a quest " + q.getName());
                        } else {
                            p.sendMessage(ChatColor.GREEN + "Sua bussola não consegue localizar essa quest");
                        }
                    }
                }
            }
        }
    }

    public static void mostraQuests(Player p) {

        Inventory i = Bukkit.createInventory(p, 9, "Minhas Quests");

        Quester quester = KoM.quests.getQuester(p.getUniqueId());

        // FIXME: Using public API instead of protected fields
        if (quester.getCurrentQuests().isEmpty()) {
            p.sendMessage(ChatColor.RED + "Voce nao está em nenhuma quest");
            return;
        } else {
            for (Quest q : quester.getCurrentQuests().keySet()) {
                ItemStack item = new ItemStack(Material.BOOK_AND_QUILL, 1);
                ItemMeta meta = item.getItemMeta();
                // FIXME: getObjectivesReal() doesn't exist, using getCurrentObjectives() instead
                List<String> lore = quester.getCurrentObjectives(q, false);
                meta.setDisplayName(ChatColor.GOLD + q.getName());
                lore = quester.getCurrentObjectives(q, false);
                lore.add(ChatColor.GREEN + "" + ChatColor.BOLD + "Clique para Apontar");
                meta.setLore(lore);
                item.setItemMeta(meta);
                i.addItem(item);
            }
        }

        p.openInventory(i);

    }

    public static int XP_MOD = 50;

    public static void listaQuests(Player p) {

        Inventory i = Bukkit.createInventory(p, 9 * 5, "Quests Possiveis");

        Quester quester = KoM.quests.getQuester(p.getUniqueId());
        List<Quest> paraFazer = new ArrayList<Quest>();

        for (Quest q : KoM.quests.getQuests()) {

            // FIXME: Using public API instead of protected/private fields
            if (q.testRequirements(quester) && !quester.getCompletedQuests().contains(q.getName())) {

                try {
                
                ItemStack icone = new ItemStack(Material.BOOK_AND_QUILL, 1);
                ItemMeta meta = icone.getItemMeta();

                meta.setDisplayName(ChatColor.AQUA + q.getName());
                List<String> lore = new ArrayList<String>();

                int nivel = 0;

                // FIXME: commands field doesn't exist, using Rewards API
                if (q.getRewards().getCommands() != null && q.getRewards().getCommands().size() > 0) {
                    for (String com : q.getRewards().getCommands()) {
                        if (com.contains("darxp")) {
                            nivel = Integer.valueOf(com.split(" ")[2]);
                        }
                    }
                }

                int xp = XP.getExpPorAcao(nivel) * XP_MOD;

                // FIXME: customRequirements field doesn't exist, using Requirements API
                if (q.getRequirements().getCustomRequirements() != null && q.getRequirements().getCustomRequirements().containsKey("Nivel KoM")) {
                    Map<String, Object> mapa = q.getRequirements().getCustomRequirements().get("Nivel KoM");
                    if (mapa != null) {
                        KoM.debug("MAPA " + mapa.keySet().toString());
                        nivel = Integer.valueOf((String) mapa.get("Level"));
                        lore.add(ChatColor.GREEN + "Nivel Minimo: " + ChatColor.YELLOW + nivel);
                    }

                }

                lore.add(ChatColor.GREEN + "XP: " + ChatColor.YELLOW + xp);
                if (nivel == 0) {
                    lore.add(ChatColor.RED + "[ Quest sem XP ]");
                    //if (p.isOp()) {
                    //    lore.add(ChatColor.RED + "Essa quest ta sem recompensa /darxp <mano> <nivel>");
                    //}
                }

                // FIXME: Using public API instead of protected fields
                if (q.getNpcStart() != null) {
                    // no mesmo mundo
                    Location npcLoc = getNpcLocation(q.getNpcStart());
                    if (npcLoc != null && npcLoc.getWorld().getName().equalsIgnoreCase("dungeon")) {
                        lore.add(ChatColor.GREEN + "Local: " + ChatColor.YELLOW + " Algum lugar macabro por aí.");
                    } else {
                        if (npcLoc != null && npcLoc.getWorld().getName().equalsIgnoreCase(p.getWorld().getName())) {
                            int distancia = ((Double) npcLoc.distance(p.getLocation())).intValue();
                            lore.add(ChatColor.GREEN + "Distância: " + ChatColor.YELLOW + distancia + " blocos");
                            lore.add(ChatColor.GREEN + "NPC: " + ChatColor.YELLOW + q.getNpcStart().getName());
                        } else {
                            lore.add(ChatColor.GREEN + "NPC não foi encontrado.");
                        }
                    }
                } else {
                    if (q.getBlockStart() != null) {
                        if (q.getBlockStart().getWorld().getName().equalsIgnoreCase("dungeon")) {
                            lore.add(ChatColor.GREEN + "Local: " + ChatColor.YELLOW + " Algum lugar macabro por aí.");
                        } else {
                            if (q.getBlockStart().getWorld().getName().equalsIgnoreCase(p.getWorld().getName())) {
                                try {
                                    int distancia = ((Double) q.getBlockStart().distance(p.getLocation())).intValue();
                                    lore.add(ChatColor.GREEN + "Distância: " + ChatColor.YELLOW + distancia + " blocos");
                                } catch(Exception e) {
                                    e.printStackTrace();
                                }
                            } else {
                                lore.add(ChatColor.GREEN + "Bloco não foi encontrado.");
                            }
                        }
                        lore.add(ChatColor.GREEN + "Bloco de Início: " + ChatColor.YELLOW + LangMinecraft.get().get(new ItemStack(q.getBlockStart().getBlock().getType())));
                    }
                }

                lore.add(ChatColor.YELLOW + "" + ChatColor.BOLD + "Clique para Apontar na Bussola");

                meta.setLore(lore);
                icone.setItemMeta(meta);
                i.addItem(icone);
                
                } catch(Throwable e) {
                    e.printStackTrace();
                }

            }
        }

        p.openInventory(i);
        p.sendMessage(ChatColor.GREEN + "Voce está vendo as quests que voce pode fazer.");
    }
}
