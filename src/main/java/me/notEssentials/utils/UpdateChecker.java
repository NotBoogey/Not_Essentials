package me.notEssentials.utils;

import me.notEssentials.NotEssentials;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UpdateChecker implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String LATEST_API = "https://api.github.com/repos/th11rushbase1234com-commits/Not_Essentials/releases/latest";
    private static final Pattern TAG_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ASSET_URL_PATTERN = Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.jar)\"");

    private final NotEssentials plugin;
    private volatile String latestVersion;
    private volatile String downloadUrl;

    public UpdateChecker(NotEssentials plugin) {
        this.plugin = plugin;
    }

    public void checkAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest req = HttpRequest.newBuilder(URI.create(LATEST_API))
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "Not_Essentials")
                        .GET()
                        .build();
                HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() != 200) return;

                String body = res.body();
                Matcher tagMatcher = TAG_PATTERN.matcher(body);
                if (tagMatcher.find()) {
                    latestVersion = tagMatcher.group(1).replaceFirst("^v", "");
                }
                Matcher urlMatcher = ASSET_URL_PATTERN.matcher(body);
                if (urlMatcher.find()) {
                    downloadUrl = urlMatcher.group(1);
                }

                String current = plugin.getPluginMeta().getVersion();
                if (latestVersion != null && !latestVersion.equalsIgnoreCase(current)) {
                    plugin.getComponentLogger().info(MM.deserialize(
                            "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> "
                                    + "<yellow>Update available:</yellow> <aqua>v" + latestVersion + "</aqua> "
                                    + "<gray>(current: v" + current + "). Run</gray> <white>/ne update</white>"
                    ));
                }
            } catch (Exception ignored) {
            }
        });
    }

    @EventHandler
    public void onAdminJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPermission("not.admin") && !player.hasPermission("not.reload")) return;
        String current = plugin.getPluginMeta().getVersion();
        if (latestVersion != null && !latestVersion.equalsIgnoreCase(current)) {
            player.sendMessage(MM.deserialize(
                    "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> "
                            + "<yellow>Update available:</yellow> <aqua>v" + latestVersion + "</aqua> "
                            + "<gray>— run</gray> <white>/ne update</white> <gray>to download.</gray>"
            ));
        }
    }

    public void downloadUpdate(CommandSender sender) {
        if (downloadUrl == null) {
            sender.sendMessage(MM.deserialize("<red>No update URL found yet. Try again in a moment.</red>"));
            return;
        }
        sender.sendMessage(MM.deserialize("<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> <gray>Downloading update...</gray>"));
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                File updateDir = new File(plugin.getDataFolder().getParentFile(), "update");
                if (!updateDir.exists()) updateDir.mkdirs();
                String currentJarName = new File(UpdateChecker.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getName();
                if (!currentJarName.endsWith(".jar")) currentJarName = "Not_Essentials.jar";
                File outFile = new File(updateDir, currentJarName);

                HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build();
                HttpRequest req = HttpRequest.newBuilder(URI.create(downloadUrl))
                        .header("User-Agent", "Not_Essentials")
                        .GET()
                        .build();
                HttpResponse<InputStream> res = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
                if (res.statusCode() != 200) {
                    sender.sendMessage(MM.deserialize("<red>Download failed (HTTP " + res.statusCode() + ").</red>"));
                    return;
                }
                try (InputStream in = res.body()) {
                    Files.copy(in, outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                sender.sendMessage(MM.deserialize(
                        "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> <dark_gray>>></dark_gray> "
                                + "<green>Downloaded to</green> <white>plugins/update/Not_Essentials.jar</white><green>! Restart the server to apply.</green>"
                ));
            } catch (Exception e) {
                sender.sendMessage(MM.deserialize("<red>Update download failed: " + e.getMessage() + "</red>"));
            }
        });
    }
}
