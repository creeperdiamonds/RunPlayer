package net.callicamc.runfor;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import java.util.Set;
import java.util.UUID;

public class PermissiveWrapper implements CommandSender {
    private final Player base;

    public PermissiveWrapper(Player player) {
        this.base = player;
    }

    // Standard Permissions
    @Override public boolean hasPermission(String s) { return true; }
    @Override public boolean hasPermission(Permission p) { return true; }
    @Override public boolean isPermissionSet(String s) { return true; }
    @Override public boolean isPermissionSet(Permission p) { return true; }
    @Override public boolean isOp() { return true; }
    
    public void recalculatePermissions() { }

    // Messaging
    @Override public void sendMessage(String s) { base.sendMessage(s); }
    @Override public void sendMessage(String[] strings) { base.sendMessage(strings); }

    public void sendMessage(UUID uuid, String s) { base.sendMessage(s); }
    public void sendMessage(UUID uuid, String[] strings) { base.sendMessage(strings); }

    // Identity
    @Override public String getName() { return base.getName(); }
    
    // --- THIS WAS THE FIX (Removed @Override) ---
    public Player getPlayer() { return base; }
    
    @Override public org.bukkit.Server getServer() { return Bukkit.getServer(); }
    @Override public Spigot spigot() { return base.spigot(); }

    // Boilerplate
    @Override public void setOp(boolean value) { base.setOp(value); }
    @Override public PermissionAttachment addAttachment(Plugin p) { return base.addAttachment(p); }
    @Override public void removeAttachment(PermissionAttachment a) { base.removeAttachment(a); }
    @Override public Set<PermissionAttachmentInfo> getEffectivePermissions() { return base.getEffectivePermissions(); }
    @Override public PermissionAttachment addAttachment(Plugin p, String s, boolean b) { return base.addAttachment(p, s, b); }
    @Override public PermissionAttachment addAttachment(Plugin p, int i) { return base.addAttachment(p, i); }
    @Override public PermissionAttachment addAttachment(Plugin p, String s, boolean b, int i) { return base.addAttachment(p, s, b, i); }
}
