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
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UpdateChecker implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    // Correct GitHub API endpoint
    private static final String LATEST_API =
            "https://api.github.com/repos/NotBoogey/Not_Essentials/releases/latest";

    private static final Pattern TAG_PATTERN =
            Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"");

    private static final Pattern ASSET_URL_PATTERN =
            Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.jar)\"");

    private final NotEssentials plugin;

    private final HttpClient httpClient;

    private volatile String latestVersion;
    private volatile String downloadUrl;

    public UpdateChecker(NotEssentials plugin) {
        this.plugin = plugin;

        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    // ==============================
    // UPDATE CHECK
    // ==============================

    public void checkAsync() {

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            try {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(LATEST_API))
                        .timeout(Duration.ofSeconds(30))
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "Not_Essentials")
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    plugin.getLogger().warning(
                            "GitHub API returned HTTP " + response.statusCode()
                    );
                    return;
                }

                String body = response.body();

                Matcher tagMatcher = TAG_PATTERN.matcher(body);
                Matcher assetMatcher = ASSET_URL_PATTERN.matcher(body);

                if (!tagMatcher.find()) {
                    plugin.getLogger().warning(
                            "Could not find release tag in GitHub response."
                    );
                    return;
                }

                if (!assetMatcher.find()) {
                    plugin.getLogger().warning(
                            "No .jar asset found in the latest GitHub release."
                    );
                    return;
                }

                String version = tagMatcher.group(1).replaceFirst("^[vV]", "");
                String url = assetMatcher.group(1);

                latestVersion = version;
                downloadUrl = url;

                String current = plugin.getPluginMeta().getVersion();

                if (isUpdateAvailable()) {

                    plugin.getComponentLogger().info(MM.deserialize(
                            "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> " +
                                    "<dark_gray>>> </dark_gray>" +
                                    "<yellow>Update available:</yellow> " +
                                    "<aqua>v" + version + "</aqua> " +
                                    "<gray>(current: v" + current + "). Run</gray> " +
                                    "<white>/ne update</white>"
                    ));

                } else {

                    plugin.getLogger().info(
                            "You are running the latest version (v" + current + ")."
                    );
                }

            } catch (Exception e) {

                plugin.getLogger().warning(
                        "Update check failed: " + e.getMessage()
                );

            }
        });
    }

    // ==============================
    // VERSION CHECK
    // ==============================

    public boolean isUpdateAvailable() {

        return latestVersion != null &&
                !latestVersion.equalsIgnoreCase(
                        plugin.getPluginMeta().getVersion()
                );
    }

    public String getLatestVersion() {
        return latestVersion;
    }

    // ==============================
    // ADMIN JOIN MESSAGE
    // ==============================

    @EventHandler
    public void onAdminJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        if (!player.hasPermission("not.admin")
                && !player.hasPermission("not.reload")) {
            return;
        }

        if (!isUpdateAvailable()) {
            return;
        }

        player.sendMessage(MM.deserialize(
                "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> " +
                        "<dark_gray>>> </dark_gray>" +
                        "<yellow>Update available:</yellow> " +
                        "<aqua>v" + latestVersion + "</aqua> " +
                        "<gray>— run</gray> " +
                        "<white>/ne update</white> " +
                        "<gray>to download.</gray>"
        ));
    }

    // ==============================
    // DOWNLOAD UPDATE
    // ==============================

    public void downloadUpdate(CommandSender sender) {

        String url = downloadUrl;

        if (url == null) {

            sender.sendMessage(MM.deserialize(
                    "<red>Update information is not available yet. Try again in a moment.</red>"
            ));

            return;
        }

        if (!isUpdateAvailable()) {

            sender.sendMessage(MM.deserialize(
                    "<green>You are already running the latest version!</green>"
            ));

            return;
        }

        sender.sendMessage(MM.deserialize(
                "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> " +
                        "<dark_gray>>> </dark_gray>" +
                        "<gray>Downloading v" + latestVersion + "...</gray>"
        ));

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            try {

                // plugins/update/
                File updateDir = new File(
                        plugin.getDataFolder().getParentFile(),
                        "update"
                );

                Files.createDirectories(updateDir.toPath());

                // Find currently installed JAR name
                File currentJar = new File(
                        UpdateChecker.class.getProtectionDomain()
                                .getCodeSource()
                                .getLocation()
                                .toURI()
                );

                String jarName = currentJar.getName();

                if (!jarName.toLowerCase().endsWith(".jar")) {
                    jarName = plugin.getName() + ".jar";
                }

                File outputFile = new File(updateDir, jarName);

                // Download
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofMinutes(3))
                        .header("User-Agent", "Not_Essentials")
                        .header("Accept", "application/octet-stream")
                        .GET()
                        .build();

                HttpResponse<InputStream> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofInputStream()
                );

                if (response.statusCode() != 200) {

                    response.body().close();

                    sendMessage(sender,
                            "<red>Download failed! HTTP " +
                                    response.statusCode() + "</red>"
                    );

                    return;
                }

                // Save JAR
                try (InputStream input = response.body()) {

                    Files.copy(
                            input,
                            outputFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING
                    );
                }

                // Verify downloaded file
                if (!outputFile.exists() || outputFile.length() == 0) {

                    Files.deleteIfExists(outputFile.toPath());

                    sendMessage(sender,
                            "<red>Downloaded file is empty or invalid.</red>"
                    );

                    return;
                }

                plugin.getLogger().info(
                        "Successfully downloaded update to: " +
                                outputFile.getAbsolutePath()
                );

                sendMessage(sender,
                        "<gradient:#00D4FF:#007BFF>Not Essentials</gradient> " +
                                "<dark_gray>>> </dark_gray>" +
                                "<green>Update downloaded successfully!</green> " +
                                "<gray>Saved to</gray> " +
                                "<white>plugins/update/" + jarName + "</white>" +
                                "<gray>. Restart the server to apply.</gray>"
                );

            } catch (Exception e) {

                plugin.getLogger().severe(
                        "Update download failed: " + e.getMessage()
                );

                sendMessage(sender,
                        "<red>Update download failed: " +
                                e.getMessage() + "</red>"
                );
            }
        });
    }

    // ==============================
    // SAFE MESSAGE SENDING
    // ==============================

    private void sendMessage(CommandSender sender, String message) {

        Bukkit.getScheduler().runTask(plugin, () ->
                sender.sendMessage(MM.deserialize(message))
        );
    }
}
