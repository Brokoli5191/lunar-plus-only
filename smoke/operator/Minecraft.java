package net.minecraft.client;

import net.minecraft.client.multiplayer.*;
import net.minecraft.client.player.LocalPlayer;

/** Offline stand-in. Compiled into a separate test directory only. */
public class Minecraft {
    private static final Minecraft GAME = new Minecraft();
    public ServerData server = new ServerData();
    public ClientLevel level = new ClientLevel();
    public LocalPlayer player = new LocalPlayer(level);
    public static Minecraft getInstance() { return GAME; }
    public boolean hasSingleplayerServer() { return false; }
    public ServerData getCurrentServer() { return server; }
    public ClientPacketListener getConnection() { return player == null ? null : player.connection; }
}
