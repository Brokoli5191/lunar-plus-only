package net.minecraft.client.player;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.level.Level;

public class LocalPlayer {
    public PermissionSet rank = PermissionSet.NO_PERMISSIONS;
    public ClientPacketListener connection = new ClientPacketListener();
    private final Level level;
    public LocalPlayer(Level level) { this.level = level; }
    public Level level() { return level; }
    public PermissionSet permissions() { return rank; }
}
