package local.lunarplus.modules;

import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;

/** Use the server-issued game master permission as the multiplayer equivalent
 * of an integrated world with commands. Never grant permissions or send commands. */
public final class OperatorSession {
    private static BiConsumer<String, Boolean> onChange;
    private static Object lastConnection;
    private OperatorSession() {}

    static boolean authorized(PermissionSet permissions) {
        return permissions != null && permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    private static boolean current(Minecraft game) {
        if (game == null || game.player == null || game.level == null || game.hasSingleplayerServer()
                || game.player.level() != game.level || game.getConnection() == null
                || game.player.connection != game.getConnection()) return false;
        var server = game.getCurrentServer();
        return server != null && !server.isRealm() && !server.isLan()
                && server.ip != null && !server.ip.isBlank() && authorized(game.player.permissions());
    }

    public static boolean available() {
        return current(Minecraft.getInstance());
    }

    /** Only the module's own world-type condition. Lunar's server policy, profile
     * toggle, and any separate restrictions are still evaluated by the client. */
    public static Predicate<String> worldSelection(Predicate<String> original) {
        return address -> {
            if (!original.test(address)) return false;
            var game = Minecraft.getInstance();
            return !current(game) || !game.getCurrentServer().ip.equalsIgnoreCase(address);
        };
    }

    public static void listen(BiConsumer<String, Boolean> refresh) {
        onChange = refresh;
        lastConnection = null;
    }

    public static void tick(Minecraft game) {
        if (onChange == null) return;
        var connection = current(game) ? game.getConnection() : null;
        if (lastConnection == connection) return;
        lastConnection = connection;
        var server = game.getCurrentServer();
        onChange.accept(server == null ? null : server.ip, connection != null);
    }
}
