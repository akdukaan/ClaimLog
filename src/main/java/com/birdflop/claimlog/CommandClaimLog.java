package com.birdflop.claimlog;

import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class CommandClaimLog implements TabExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            return false; // show usage
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("claimlog.command.reload")) {
                Lang.sendMessage(sender, Lang.COMMAND_NO_PERMISSION);
                return true;
            }

            Config.reload();
            Lang.reload();
            History.reload();
            if (!ClaimLog.plugin.isEnabled()) {
                Lang.sendMessage(sender, "<red>ClaimLog was disabled because it couldn't load history.yml. Check the server log.");
                return true;
            }

            Lang.sendMessage(sender, "<green>" + ClaimLog.plugin.getName() + " v" + ClaimLog.plugin.getDescription().getVersion() + " reloaded");
            return true;
        }

        if (args[0].equalsIgnoreCase("here")) {
            if (!(sender instanceof Player)) {
                Lang.sendMessage(sender, Lang.COMMAND_PLAYERS_ONLY);
                return true;
            }
            Player player = (Player) sender;
            if (!sender.hasPermission("claimlog.command.here")) {
                Lang.sendMessage(sender, Lang.COMMAND_NO_PERMISSION);
                return true;
            }
            Location location = player.getLocation();
            Claim claim = GriefPrevention.instance.dataStore.getClaimAt(location, true, null);
            if (claim == null) {
                Lang.sendMessage(player, Lang.CLAIM_DOESNT_EXIST);
                return true;
            }
            String claimId = claim.getID().toString();
            String claimHistory = Util.getClaimHistoryString(claimId);
            Lang.sendMessage(sender, claimHistory);
            return true;
        }

        if (args[0].equalsIgnoreCase("player")) {
            if (!sender.hasPermission("claimlog.command.player")) {
                Lang.sendMessage(sender, Lang.COMMAND_NO_PERMISSION);
                return true;
            }
            if (args.length <= 1) {
                return false; // show usage
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (target.getName() == null) {
                String message = Lang.PLAYER_DOESNT_EXIST.replace("{player}", args[1]);
                Lang.sendMessage(sender, message);
                return true;
            }
            Vector<Claim> claims = GriefPrevention.instance.dataStore.getPlayerData(target.getUniqueId()).getClaims();
            List<String> deletedClaims = History.history.getStringList("deleted-claims." + target.getUniqueId());
            // Claims this player gave away, leaving out any already listed as owned or deleted
            List<String> transferredClaims = History.history.getStringList("transferred-claims." + target.getUniqueId());
            transferredClaims.removeAll(deletedClaims);
            for (Claim claim : claims) {
                transferredClaims.remove(String.valueOf(claim.getID()));
            }
            // getOfflinePlayer echoes back unknown names, so the name check above does not catch them
            if (claims.isEmpty() && deletedClaims.isEmpty() && transferredClaims.isEmpty() && !target.isOnline() && !target.hasPlayedBefore()) {
                Lang.sendMessage(sender, Lang.PLAYER_DOESNT_EXIST.replace("{player}", args[1]));
                return true;
            }
            String message = Lang.CLAIM_LIST_PLAYER;
            message = message.replace("{player}", target.getName());

            StringBuilder claimsList = new StringBuilder();
            for (Claim claim : claims) {
                String claimHistory = Util.getClaimHistoryString(String.valueOf(claim.getID()));
                String color = Util.stringToHexColor(claim.getLesserBoundaryCorner().getWorld().getName());
                claimsList.append("<").append(color).append(">")
                        .append("<hover:show_text:\"").append(Util.escapeQuoted(claimHistory)).append("\">")
                        .append("<click:suggest_command:/claimlog claim ").append(claim.getID()).append(">")
                        .append(claim.getID()).append("<reset> ");
            }
            for (String claim : deletedClaims) {
                String claimHistory = Util.getClaimHistoryString(claim);
                List<Map<?,?>> claimLog = History.history.getMapList("claim-history." + claim);
                Object world = claimLog.isEmpty() ? null : claimLog.get(claimLog.size() - 1).get("world");
                String color = Util.stringToHexColor(String.valueOf(world));
                claimsList.append("<").append(color).append("><st>")
                        .append("<hover:show_text:\"").append(Util.escapeQuoted(claimHistory)).append("\">")
                        .append("<click:suggest_command:/claimlog claim ").append(claim).append(">")
                        .append(claim).append("<reset> ");
            }
            for (String claim : transferredClaims) {
                String claimHistory = Util.getClaimHistoryString(claim);
                Object world = null;
                for (Map<?,?> map : History.history.getMapList("claim-history." + claim)) {
                    if (map.get("world") != null) world = map.get("world");
                }
                String color = Util.stringToHexColor(String.valueOf(world));
                claimsList.append("<").append(color).append("><i>")
                        .append("<hover:show_text:\"").append(Util.escapeQuoted(claimHistory)).append("\">")
                        .append("<click:suggest_command:/claimlog claim ").append(claim).append(">")
                        .append(claim).append("<reset> ");
            }
            message = message.replace("{claims}",claimsList.toString());
            Lang.sendMessage(sender, message);

            return true;
        }

        if (args[0].equalsIgnoreCase("claim")) {
            if (!sender.hasPermission("claimlog.command.claim")) {
                Lang.sendMessage(sender, Lang.COMMAND_NO_PERMISSION);
                return true;
            }
            if (args.length <= 1) {
                return false; // show usage
            }

            String claimHistory = Util.getClaimHistoryString(args[1]);
            Lang.sendMessage(sender, Lang.CLAIM_HISTORY_HEADER.replace("{claim}", args[1]));
            Lang.sendMessage(sender, claimHistory);
            return true;
        }
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        ArrayList<String> list = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("claimlog.command.here")) {
                list.add("here");
            }
            if (sender.hasPermission("claimlog.command.claim")) {
                list.add("claim");
            }
            if (sender.hasPermission("claimlog.command.player")) {
                list.add("player");
            }
            if (sender.hasPermission("claimlog.command.reload")) {
                list.add("reload");
            }
            return StringUtil.copyPartialMatches(args[0], list, new ArrayList<>());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("player")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                list.add(player.getName());
            }
        }

        return list;
    }
}
