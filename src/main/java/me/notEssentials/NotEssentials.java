package me.notEssentials;

import me.notEssentials.commands.GamemodeCommand;
import me.notEssentials.commands.GodCommand;
import me.notEssentials.commands.NotEssentialsCommand;
import me.notEssentials.commands.PlayerViewCommand;
import me.notEssentials.commands.RankCommand;
import me.notEssentials.commands.SpawnCommand;
import me.notEssentials.commands.VanishCommand;
import me.notEssentials.commands.WaystoneCommand;
import me.notEssentials.listeners.ForbiddenItemListener;
import me.notEssentials.listeners.JoinLeaveListener;
import me.notEssentials.listeners.PlayerViewListener;
import me.notEssentials.listeners.RankDisplayListener;
import me.notEssentials.listeners.RankGUIListener;
import me.notEssentials.listeners.TabListener;
import me.notEssentials.listeners.VanishListener;
import me.notEssentials.listeners.VillageListener;
import me.notEssentials.listeners.WaystoneListener;
import me.notEssentials.managers.RankManager;
import me.notEssentials.managers.TabManager;
import me.notEssentials.managers.VillageManager;
import me.notEssentials.managers.WaystoneManager;
import me.notEssentials.utils.ChatInputUtil;
import me.notEssentials.utils.UpdateChecker;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class NotEssentials extends JavaPlugin {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private TabManager tabManager;
    private RankManager rankManager;

    public RankManager getRankManager() {
        return rankManager;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();

        tabManager = new TabManager(this);
        WaystoneManager waystoneManager = new WaystoneManager(this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (WaystoneManager.Waystone ws : waystoneManager.getAllWaystones()) {
                org.bukkit.Location base = ws.getBaseLocation();
                if (base == null || !base.getChunk().isLoaded()) continue;
                for (org.bukkit.entity.Player player : base.getWorld().getPlayers()) {
                    if (waystoneManager.isUnlocked(player, ws)
                            && player.getLocation().distanceSquared(base) <= 48 * 48) {
                        player.spawnParticle(
                                org.bukkit.Particle.ENCHANT,
                                base.getX() + 0.5,
                                base.getY() + 2.6,
                                base.getZ() + 0.5,
                                6, 0.35, 0.35, 0.35, 0.1
                        );
                        player.spawnParticle(
                                org.bukkit.Particle.FIREFLY,
                                base.getX() + 0.5,
                                base.getY() + 2.0,
                                base.getZ() + 0.5,
                                2, 0.8, 0.9, 0.8, 0.01
                        );
                    }
                }
            }
        }, 20L, 10L);
        VillageManager villageManager = new VillageManager(this, waystoneManager);
        this.rankManager = new RankManager(this);
        ChatInputUtil chatInputUtil = new ChatInputUtil(this);
        getServer().getPluginManager().registerEvents(chatInputUtil, this);
        getServer().getPluginManager().registerEvents(new JoinLeaveListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerViewListener(chatInputUtil), this);
        getServer().getPluginManager().registerEvents(new VanishListener(this), this);
        getServer().getPluginManager().registerEvents(new TabListener(tabManager), this);
        getServer().getPluginManager().registerEvents(new VillageListener(villageManager), this);
        getServer().getPluginManager().registerEvents(new WaystoneListener(waystoneManager, chatInputUtil), this);
        getServer().getPluginManager().registerEvents(new ForbiddenItemListener(this), this);
        getServer().getPluginManager().registerEvents(new RankDisplayListener(this, rankManager), this);
        getServer().getPluginManager().registerEvents(new RankGUIListener(rankManager, chatInputUtil), this);

        UpdateChecker updateChecker = new UpdateChecker(this);
        getServer().getPluginManager().registerEvents(updateChecker, this);
        updateChecker.checkAsync();

        PluginCommand pvCommand = getCommand("playerview");
        if (pvCommand != null) {
            PlayerViewCommand executor = new PlayerViewCommand();
            pvCommand.setExecutor(executor);
            pvCommand.setTabCompleter(executor);
        }

        PluginCommand neCommand = getCommand("notessentials");
        if (neCommand != null) {
            NotEssentialsCommand neExecutor = new NotEssentialsCommand(this, tabManager, villageManager, waystoneManager, rankManager, updateChecker);
            neCommand.setExecutor(neExecutor);
            neCommand.setTabCompleter(neExecutor);
        }

        PluginCommand rankCmd = getCommand("rank");
        if (rankCmd != null) {
            RankCommand rankExecutor = new RankCommand(rankManager);
            rankCmd.setExecutor(rankExecutor);
            rankCmd.setTabCompleter(rankExecutor);
        }

        SpawnCommand spawnCommand = new SpawnCommand(this);
        PluginCommand setSpawnCmd = getCommand("setspawn");
        if (setSpawnCmd != null) setSpawnCmd.setExecutor(spawnCommand);
        PluginCommand spawnCmd = getCommand("spawn");
        if (spawnCmd != null) spawnCmd.setExecutor(spawnCommand);

        PluginCommand vanishCmd = getCommand("vanish");
        if (vanishCmd != null) vanishCmd.setExecutor(new VanishCommand(this));

        GamemodeCommand gmCmd = new GamemodeCommand();
        for (String name : new String[]{"gamemode", "gmc", "gms", "gma", "gmsp"}) {
            PluginCommand cmd = getCommand(name);
            if (cmd != null) {
                cmd.setExecutor(gmCmd);
                cmd.setTabCompleter(gmCmd);
            }
        }

        GodCommand godCmd = new GodCommand();
        getServer().getPluginManager().registerEvents(godCmd, this);
        PluginCommand god = getCommand("god");
        if (god != null) {
            god.setExecutor(godCmd);
            god.setTabCompleter(godCmd);
        }

        PluginCommand waystoneCmd = getCommand("waystone");
        if (waystoneCmd != null) {
            WaystoneCommand wsExecutor = new WaystoneCommand(waystoneManager);
            waystoneCmd.setExecutor(wsExecutor);
            waystoneCmd.setTabCompleter(wsExecutor);
        }



        String version = getPluginMeta().getVersion();
        getComponentLogger().info(MINI_MESSAGE.deserialize(
                "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> "
                        + "<gray>Status:</gray> <green>ENABLED</green> "
                        + "<dark_gray>|</dark_gray> <gray>Version:</gray> <aqua>v" + version + "</aqua>"
        ));
    }

    @Override
    public void onDisable() {
        if (tabManager != null) {
            tabManager.stop();
        }
        String version = getPluginMeta().getVersion();
        getComponentLogger().info(MINI_MESSAGE.deserialize(
                "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> "
                        + "<gray>Status:</gray> <red>DISABLED</red> "
                        + "<dark_gray>|</dark_gray> <gray>Version:</gray> <aqua>v" + version + "</aqua>"
        ));
    }
}
