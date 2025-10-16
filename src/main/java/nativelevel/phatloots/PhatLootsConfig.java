package nativelevel.phatloots;

import nativelevel.phatloots.commands.LootCommand;
import nativelevel.phatloots.listeners.MobListener;
import nativelevel.phatloots.listeners.PhatLootsListener;
import nativelevel.phatloots.loot.Item;
import nativelevel.phatloots.loot.LootCollection;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import nativelevel.KoM;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Loads Config settings for the PhatLoots plugin
 *
 * @author Codisimus
 */
public class PhatLootsConfig {

    public static boolean debug;
    static int defaultDays; //Default cooldown time
    static int defaultHours;
    static int defaultMinutes;
    static int defaultSeconds;
    public static int defaultLowerNumberOfLoots; //Default collection range
    public static int defaultUpperNumberOfLoots;
    static boolean defaultGlobal;
    static boolean defaultRound;
    static boolean defaultAutoLoot;
    static boolean defaultBreakAndRespawn;
    static boolean restrictAll; //True if all PhatLoots should require permission
    static HashSet<String> restricted = new HashSet();
    public static String lootBagKey;
    public static String permission;
    public static String moneyLooted;
    public static String moneyCharged;
    public static String insufficientFunds;
    public static String experienceLooted;
    public static String autoLoot;
    public static String chestTimeRemaining;
    public static String emptyChestTimeRemaining;
    public static String commandTimeRemaining;
    public static String dispenserTimeRemaining;
    public static String overflow;
    public static String mobTimeRemaining;
    public static String mobDroppedMoney;
    public static String mobDroppedItem;
    public static String mobDroppedExperience;
    public static String lootMessage;
    public static String lootBroadcast;

    public static String tierPrefix;

    public static void load() {
        FileConfiguration config = new YamlConfiguration();
        File PvP = new File("plugins" + File.separator + "Kom" + File.separator + "configLoots.yml");
        boolean isNewFile = false;
        if (!PvP.exists()) {
            try {
                PvP.createNewFile();
                isNewFile = true;
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        try {
            config.load(PvP);

            // If file is new or empty, populate with defaults
            if (isNewFile || config.getKeys(false).isEmpty()) {
                setDefaults(config);
                config.save(PvP);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } catch (InvalidConfigurationException ex) {
            ex.printStackTrace();
        }

        //Check for an outdated config.yml file
        if (config.get("LootBonusPermissions", null) == null) {
            PhatLoots.logger.warning("Your config.yml file is outdated! To get the most out of this plugin please (re)move the old file so a new one can be generated.");
        }

        debug = config.getBoolean("Debug");


        /* LINKABLES */
        KoM.log.info("Load config PL");

        for (String string : config.getStringList("Blocks")) {
            Material mat = Material.matchMaterial(string);
            if (mat != null) {
                PhatLoots.types.put(mat, null);
                KoM.log.info("LINKABLE: " + mat.name());
            }
        }
        ConfigurationSection section = config.getConfigurationSection("AutoLink");
        if (section != null) {
            for (String world : section.getKeys(false)) {
                ConfigurationSection worldSection = section.getConfigurationSection(world);
                for (String string : worldSection.getKeys(false)) {
                    Material mat = Material.matchMaterial(string);
                    if (mat != null) {
                        if (PhatLoots.types.get(mat) == null) {
                            PhatLoots.types.put(mat, new HashMap());
                        }
                        PhatLoots.types.get(mat).put(world, worldSection.getString(string));
                    }
                }
            }
        }


        /* MOB LOOTS */
        PhatLoot.replaceMobLoot = config.getBoolean("ReplaceMobLoot");
        PhatLoot.onlyDropLootOnPlayerKill = config.getBoolean("OnlyDropLootWhenKilledByPlayer");
        PhatLoot.onlyDropExpOnPlayerKill = config.getBoolean("OnlyDropExpWhenKilledByPlayer");
        PhatLoot.chanceOfDrop = (float) (config.getDouble("MobLootDropPercentage") / 100.0D);
        PhatLoot.lootingBonusPerLvl = config.getDouble("LootingBonusPerLevel");
        MobListener.mobTypes = config.getBoolean("MobTypes");
        MobListener.namedMobs = config.getBoolean("NamedMobs");


        /* MESSAGES */
        section = config.getConfigurationSection("Messages");
        permission = getString(section, "Permission");
        experienceLooted = getString(section, "ExperienceLooted");
        moneyLooted = getString(section, "MoneyLooted");
        moneyCharged = getString(section, "MoneyCharged");
        insufficientFunds = getString(section, "InsufficientFunds");
        autoLoot = getString(section, "AutoLoot");
        overflow = getString(section, "Overflow");
        chestTimeRemaining = getString(section, "ChestTimeRemaining");
        emptyChestTimeRemaining = getString(section, "EmptyChestTimeRemaining");
        commandTimeRemaining = getString(section, "CommandTimeRemaining");
        dispenserTimeRemaining = getString(section, "DispenserTimeRemaining");
        mobTimeRemaining = getString(section, "MobTimeRemaining");
        mobDroppedMoney = getString(section, "MobDroppedMoney");
        mobDroppedItem = getString(section, "MobDroppedItem");
        mobDroppedExperience = getString(section, "MobDroppedExperience");
        lootMessage = getString(section, "LootMessage");
        lootBroadcast = getString(section, "LootBroadcast");

        PhatLootChest.chestName = getString(config, "ChestName");

        tierPrefix = getString(config, "MythicDropsTierColor");


        /* TAGS */
        Item.damageTags = config.getBoolean("UseDamageTags");
        if (Item.damageTags) {
            Item.damageString = getString(config, "<dam>");
            Item.holyString = getString(config, "<holy>");
            Item.fireString = getString(config, "<fire>");
            Item.bugString = getString(config, "<bug>");
            Item.thornsString = getString(config, "<thorns>");
            Item.defenseString = getString(config, "<def>");
            Item.fireDefenseString = getString(config, "<firedef>");
            Item.rangeDefenseString = getString(config, "<rangedef>");
            Item.blastDefenseString = getString(config, "<blastdef>");
            Item.fallDefenseString = getString(config, "<falldef>");
        }


        /* DEFAULTS */
        section = config.getConfigurationSection("Defaults");
        if (section != null) {
            defaultGlobal = section.getBoolean("GlobalReset");
            defaultRound = section.getBoolean("RoundDownTime");
            String itemsPerColl = section.getString("ItemsPerColl");
            if (itemsPerColl != null) {
                //This amount may be set as a range
                int index = itemsPerColl.indexOf('-');
                if (index == -1) { //Single number
                    int numberOfLoots = Integer.parseInt(itemsPerColl);
                    defaultLowerNumberOfLoots = numberOfLoots;
                    defaultUpperNumberOfLoots = numberOfLoots;
                } else { //Range
                    defaultLowerNumberOfLoots = Integer.parseInt(itemsPerColl.substring(0, index));
                    defaultUpperNumberOfLoots = Integer.parseInt(itemsPerColl.substring(index + 1));
                }
            }
            defaultAutoLoot = section.getBoolean("AutoLoot");
            defaultBreakAndRespawn = section.getBoolean("BreakAndRespawn");

            ConfigurationSection resetTimeSection = section.getConfigurationSection("ResetTime");
            if (resetTimeSection != null) {
                defaultDays = resetTimeSection.getInt("Days");
                defaultHours = resetTimeSection.getInt("Hours");
                defaultMinutes = resetTimeSection.getInt("Minutes");
                defaultSeconds = resetTimeSection.getInt("Seconds");
            }
        }


        /* OTHER */
        restrictAll = config.getBoolean("RestrictAll");
        restricted.addAll(config.getStringList("RestrictedPhatLoots"));
        for (String string : restricted) {
            string = ChatColor.translateAlternateColorCodes('&', string);
        }
        String lootBagKeyValue = config.getString("LootBagKey");
        lootBagKey = lootBagKeyValue != null ? ChatColor.translateAlternateColorCodes('&', lootBagKeyValue) : null;
        Item.tierNotify = config.getInt("MinimumTierNotification");
        LootCommand.setUnlockable = config.getBoolean("SetChestsAsUnlockable");
        PhatLoot.decimals = config.getBoolean("DivideMoneyAmountBy100");
        PhatLoot.soundOnAutoLoot = config.getBoolean("PlaySoundOnAutoLoot");
        PhatLootChest.useBreakAndRepawn = config.getBoolean("UseBreakAndRespawn");
        PhatLootChest.soundOnBreak = config.getBoolean("PlaySoundOnChestBreak");
        PhatLootChest.shuffleLoot = config.getBoolean("ShuffleLoot");
        LootCollection.allowDuplicates = config.getBoolean("AllowDuplicateItemsFromCollections");
        ForgettableInventory.delay = config.getInt("ForgetInventoryTime") * 20L;
        PhatLoot.unlink = config.getBoolean("UnlinkGlobalChestsThatNeverReset");
        PhatLoot.commandCooldown = config.getBoolean("ApplyCooldownToCommandLoot");
        PhatLoots.autoSavePeriod = config.getInt("AutoSavePeriod") * 20L;
        PhatLootsListener.autoBreakOnPunch = config.getBoolean("AutoBreakOnPunch");

        /* LORES.YML */
        String fileName = "lores.yml";
        try {
            File file = new File(PhatLoots.dataFolder, fileName);
            if (!file.exists()) {
                PhatLoots.plugin.saveResource(fileName, true);
            }

            Item.loreConfig = YamlConfiguration.loadConfiguration(file);
        } catch (Exception ex) {
            PhatLoots.logger.log(Level.SEVERE, "Failed to load " + fileName, ex);
        }


        /* TIERS.YML */
        fileName = "tiers.yml";
        try {
            File file = new File(PhatLoots.dataFolder, fileName);
            if (!file.exists()) {
                PhatLoots.plugin.saveResource(fileName, true);
            }

            Item.tiersConfig = YamlConfiguration.loadConfiguration(file);
        } catch (Exception ex) {
            PhatLoots.logger.log(Level.SEVERE, "Failed to load " + fileName, ex);
        }


        /* ENCHANTMENTS.YML */
        fileName = "enchantments.yml";
        try {
            File file = new File(PhatLoots.dataFolder, fileName);
            if (!file.exists()) {
                PhatLoots.plugin.saveResource(fileName, true);
            }

            Item.enchantmentConfig = YamlConfiguration.loadConfiguration(file);
        } catch (Exception ex) {
            PhatLoots.logger.log(Level.SEVERE, "Failed to load " + fileName, ex);
        }
    }

    /**
     * Sets default configuration values
     */
    private static void setDefaults(FileConfiguration config) {
        // Debug
        config.addDefault("Debug", false);
        config.addDefault("LootBonusPermissions", true);

        // Mob Loots
        config.addDefault("ReplaceMobLoot", false);
        config.addDefault("OnlyDropLootWhenKilledByPlayer", false);
        config.addDefault("OnlyDropExpWhenKilledByPlayer", false);
        config.addDefault("MobLootDropPercentage", 100.0);
        config.addDefault("LootingBonusPerLevel", 0.0);
        config.addDefault("MobTypes", false);
        config.addDefault("NamedMobs", false);

        // Messages
        config.createSection("Messages");
        config.set("Messages.Permission", "&cYou do not have permission to loot that.");
        config.set("Messages.ExperienceLooted", "&5You have gained &6<exp>&5 experience!");
        config.set("Messages.MoneyLooted", "&5You have gained &6<money>&5!");
        config.set("Messages.MoneyCharged", "&5You have been charged &6<money>&5!");
        config.set("Messages.InsufficientFunds", "&cYou need &6<money>&c to loot this.");
        config.set("Messages.AutoLoot", "&5Loot has been added to your inventory!");
        config.set("Messages.Overflow", "&cYour inventory is full!");
        config.set("Messages.ChestTimeRemaining", "&5You may loot this chest again in &6<time>&5.");
        config.set("Messages.EmptyChestTimeRemaining", "&5This chest will refill in &6<time>&5.");
        config.set("Messages.CommandTimeRemaining", "&5You may use this command again in &6<time>&5.");
        config.set("Messages.DispenserTimeRemaining", "&5You may use this dispenser again in &6<time>&5.");
        config.set("Messages.MobTimeRemaining", "&5You may loot this mob again in &6<time>&5.");
        config.set("Messages.MobDroppedMoney", "&5<mob> &5dropped &6<money>&5!");
        config.set("Messages.MobDroppedItem", "&5<mob> &5dropped &6<item>&5!");
        config.set("Messages.MobDroppedExperience", "&5<mob> &5dropped &6<exp>&5 experience!");
        config.set("Messages.LootMessage", "&5You received &6<item>&5!");
        config.set("Messages.LootBroadcast", "&6<player>&5 looted &6<loot>&5!");

        // Defaults
        config.createSection("Defaults");
        config.set("Defaults.GlobalReset", false);
        config.set("Defaults.RoundDownTime", false);
        config.set("Defaults.ItemsPerColl", "1");
        config.set("Defaults.AutoLoot", false);
        config.set("Defaults.BreakAndRespawn", false);
        config.createSection("Defaults.ResetTime");
        config.set("Defaults.ResetTime.Days", 0);
        config.set("Defaults.ResetTime.Hours", 0);
        config.set("Defaults.ResetTime.Minutes", 0);
        config.set("Defaults.ResetTime.Seconds", 0);

        // Other
        config.addDefault("RestrictAll", false);
        config.addDefault("LootBagKey", "&7Loot Bag");
        config.addDefault("MinimumTierNotification", 0);
        config.addDefault("SetChestsAsUnlockable", false);
        config.addDefault("DivideMoneyAmountBy100", false);
        config.addDefault("PlaySoundOnAutoLoot", true);
        config.addDefault("UseBreakAndRespawn", false);
        config.addDefault("PlaySoundOnChestBreak", true);
        config.addDefault("ShuffleLoot", false);
        config.addDefault("AllowDuplicateItemsFromCollections", false);
        config.addDefault("ForgetInventoryTime", 5);
        config.addDefault("UnlinkGlobalChestsThatNeverReset", false);
        config.addDefault("ApplyCooldownToCommandLoot", false);
        config.addDefault("AutoSavePeriod", 300);
        config.addDefault("AutoBreakOnPunch", false);
        config.addDefault("ChestName", "&4Loot Chest");
        config.addDefault("MythicDropsTierColor", "&6");

        // Tags
        config.addDefault("UseDamageTags", false);
        config.addDefault("<dam>", "&c+<amount> Damage");
        config.addDefault("<holy>", "&e+<amount> Holy Damage");
        config.addDefault("<fire>", "&6+<amount> Fire Damage");
        config.addDefault("<bug>", "&2+<amount> Bug Damage");
        config.addDefault("<thorns>", "&4+<amount> Thorns");
        config.addDefault("<def>", "&9+<amount> Defense");
        config.addDefault("<firedef>", "&6+<amount> Fire Defense");
        config.addDefault("<rangedef>", "&a+<amount> Range Defense");
        config.addDefault("<blastdef>", "&c+<amount> Blast Defense");
        config.addDefault("<falldef>", "&b+<amount> Fall Defense");

        config.options().copyDefaults(true);
    }

    /**
     * Returns the converted string that is loaded from the given configuration.
     * & will be converted to § where color codes are used
     *
     * @param config The given ConfigurationSection
     * @param key The key that leads to the requested string
     * @return The String or null if the string was not found or empty
     */
    private static String getString(ConfigurationSection config, String key) {
        // FIXME: Added null check to prevent NullPointerException
        if (config == null) {
            return null;
        }
        String value = config.getString(key);
        if (value == null || value.isEmpty()) {
            return null;
        }
        String string = ChatColor.translateAlternateColorCodes('&', value);
        return string.isEmpty() ? null : string;
    }
}
