package net.minecraft.client.multiplayer;
public class ServerData {
    public String ip = "one.example.test";
    public boolean realm;
    public boolean lan;
    public boolean isRealm() { return realm; }
    public boolean isLan() { return lan; }
}
