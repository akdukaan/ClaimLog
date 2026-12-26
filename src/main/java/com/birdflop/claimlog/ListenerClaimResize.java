package com.birdflop.claimlog;

import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.events.ClaimResizeEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.*;

public class ListenerClaimResize implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClaimResized(ClaimResizeEvent event) {
        Claim oldClaim = event.getFrom();
        String claimId = oldClaim.getID().toString();

        // Add to claim history
        Map<String, String> claimData = new HashMap<>();
        Date date = new Date();
        claimData.put("action", "resize");
        claimData.put("time", String.valueOf(date.getTime()));
        claimData.put("old-x1", String.valueOf(oldClaim.getLesserBoundaryCorner().getBlockX()));
        claimData.put("old-x2", String.valueOf(oldClaim.getGreaterBoundaryCorner().getBlockX()));
        claimData.put("old-z1", String.valueOf(oldClaim.getLesserBoundaryCorner().getBlockZ()));
        claimData.put("old-z2", String.valueOf(oldClaim.getGreaterBoundaryCorner().getBlockZ()));

        // GriefPrevention can still reject the resize after this event (e.g. overlapping another claim),
        // so wait a tick and only log it if the claim's boundaries really changed
        Bukkit.getScheduler().runTask(ClaimLog.plugin, () -> logIfResized(oldClaim, claimId, claimData));
    }

    private void logIfResized(Claim claim, String claimId, Map<String, String> claimData) {
        claimData.put("new-x1", String.valueOf(claim.getLesserBoundaryCorner().getBlockX()));
        claimData.put("new-x2", String.valueOf(claim.getGreaterBoundaryCorner().getBlockX()));
        claimData.put("new-z1", String.valueOf(claim.getLesserBoundaryCorner().getBlockZ()));
        claimData.put("new-z2", String.valueOf(claim.getGreaterBoundaryCorner().getBlockZ()));
        if (claimData.get("old-x1").equals(claimData.get("new-x1"))
                && claimData.get("old-x2").equals(claimData.get("new-x2"))
                && claimData.get("old-z1").equals(claimData.get("new-z1"))
                && claimData.get("old-z2").equals(claimData.get("new-z2"))) {
            return;
        }

        List<Map<?, ?>> rawList = History.history.getMapList("claim-history." + claimId);
        rawList.add(claimData);
        History.history.set("claim-history." + claimId, rawList);

        History.save();
    }
}
