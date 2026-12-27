package com.birdflop.claimlog;

import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.events.ClaimTransferEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.*;

public class ListenerClaimTransfer implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClaimTransfer(ClaimTransferEvent event) {
        Claim claim = event.getClaim();
        UUID oldOwner = claim.getOwnerID();
        UUID newOwner = event.getNewOwner();
        if (Objects.equals(oldOwner, newOwner)) return;
        String claimId = claim.getID().toString();

        // Remember the claim for its old owner, since GriefPrevention only lists it for the new one
        if (oldOwner != null) {
            List<String> state = History.history.getStringList("transferred-claims." + oldOwner);
            if (!state.contains(claimId)) {
                state.add(claimId);
                History.history.set("transferred-claims." + oldOwner, state);
            }
        }

        // Add to claim history
        List<Map<?, ?>> rawList = History.history.getMapList("claim-history." + claimId);
        Map<String, String> claimData = new HashMap<>();
        Date date = new Date();
        claimData.put("action", "transfer");
        claimData.put("time", String.valueOf(date.getTime()));
        claimData.put("old-owner", getName(oldOwner));
        claimData.put("new-owner", getName(newOwner));
        claimData.put("world", claim.getGreaterBoundaryCorner().getWorld().getName());
        rawList.add(claimData);
        History.history.set("claim-history." + claimId, rawList);

        History.save();
    }

    // Admin claims have no owner and are stored as an empty name
    private String getName(UUID owner) {
        if (owner == null) return "";
        String name = Bukkit.getOfflinePlayer(owner).getName();
        return name == null ? owner.toString() : name;
    }
}
