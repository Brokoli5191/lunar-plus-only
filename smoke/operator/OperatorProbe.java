import com.moonsworth.lunar.dqzijtbjmcqnnv.fahpcbegjwhcpj;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.kewlwgzrxblseh;
import com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.fieoblgxoyjelv.rqulbagwbedbcc;
import com.moonsworth.lunar.client.szqtukmelnhzeu.vcpaphjctnfutn;
import com.moonsworth.lunar.client.eqejaykhrtlfix.mhqmidaryaagqs.hkrwqtbzjxmabj;
import java.lang.reflect.Proxy;
import java.util.Optional;
import local.lunarplus.modules.OperatorSession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;

/** Exercise Fabric's transformed Lunar class against a simulated, disconnected game. */
public final class OperatorProbe {
    public static void main(String[] args) {
        var type = kewlwgzrxblseh.class;
        var bridge = type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p,m,a) -> {
            if (m.getName().equals("toString")) return "Offline client";
            if (m.getReturnType() == boolean.class) return false;
            if (m.getReturnType() == int.class) return 0;
            return null;
        }));
        fahpcbegjwhcpj.kejlmnkgfsfhbq(bridge);
        var card = new rqulbagwbedbcc();
        card.mgqoxmzdjoptoj();
        var toggle = card.eabkrsiqksurjn(vcpaphjctnfutn.liacxikqtzqtvh);
        toggle.setEnabled(true);
        var ctx = card.eabkrsiqksurjn(vcpaphjctnfutn.onrdfgeoeluain);
        var world = card.eabkrsiqksurjn(vcpaphjctnfutn.uheuncubqntmqi);
        var mc = Minecraft.getInstance();
        ctx.lzqmiknwknowjw(card, mc.server.ip);
        OperatorSession.tick(mc);
        if (world.uacmgovehenvqb() || !ctx.qyncmdfmofvrxx().equals(Optional.of(false)))
            throw new AssertionError("ordinary user");
        mc.player.rank = LevelBasedPermissionSet.GAMEMASTER;
        OperatorSession.tick(mc);
        if (!world.uacmgovehenvqb() || ctx.qyncmdfmofvrxx().isPresent() || !card.isEnabled())
            throw new AssertionError("game master");
        mc.player.rank = PermissionSet.NO_PERMISSIONS;
        OperatorSession.tick(mc);
        if (world.uacmgovehenvqb() || card.isEnabled()) throw new AssertionError("demotion");
        mc.server.ip = "two.example.test";
        mc.player.connection = new ClientPacketListener();
        mc.player.rank = LevelBasedPermissionSet.ADMIN;
        OperatorSession.tick(mc);
        if (!world.uacmgovehenvqb() || !card.isEnabled()) throw new AssertionError("second operator server");
        mc.server.lan = true;
        OperatorSession.tick(mc);
        if (card.isEnabled()) throw new AssertionError("LAN");
        mc.server.lan = false;
        mc.server.realm = true;
        OperatorSession.tick(mc);
        if (card.isEnabled()) throw new AssertionError("Realm");
        mc.server.realm = false;
        OperatorSession.tick(mc);
        if (!card.isEnabled()) throw new AssertionError("dedicated server");
        ctx.klurgziuozbkkv(card, hkrwqtbzjxmabj.SERVER, false);
        if (!ctx.qyncmdfmofvrxx().equals(Optional.of(false)) || card.isEnabled())
            throw new AssertionError("server denial");
        mc.player.rank = PermissionSet.NO_PERMISSIONS;
        OperatorSession.tick(mc);
        mc.player.rank = LevelBasedPermissionSet.OWNER;
        OperatorSession.tick(mc);
        if (!ctx.qyncmdfmofvrxx().equals(Optional.of(false)) || card.isEnabled())
            throw new AssertionError("server restriction after role change");
        mc.player = null;
        mc.server = null;
        OperatorSession.tick(mc);
        if (world.uacmgovehenvqb() || card.isEnabled()) throw new AssertionError("disconnect");
        System.out.println("PASS Speclook roles, second server, revocation, server denial and disconnect");
    }
}
