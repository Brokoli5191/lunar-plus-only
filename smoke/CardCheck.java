import local.lunarplus.modules.ExtraModules;
import com.moonsworth.lunar.dqzijtbjmcqnnv.fahpcbegjwhcpj;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.kewlwgzrxblseh;
import com.moonsworth.lunar.client.szqtukmelnhzeu.wlqmpowqqreyyo;
import java.lang.reflect.Proxy;
import java.util.*;
import com.moonsworth.lunar.client.szqtukmelnhzeu.vcpaphjctnfutn;
import com.google.gson.JsonObject;
/** Creates real Lunar module cards using a stand-in for the Minecraft client. */
public final class CardCheck {
    private static <T> T bridge(Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p,m,a) -> {
            if (m.getName().equals("toString")) return "Offline bridge";
            if (m.getName().equals("equals")) return p == a[0];
            if (m.getName().equals("hashCode")) return System.identityHashCode(p);
            if (m.getReturnType()==boolean.class) return false;
            return null;
        }));
    }
    public static void main(String[] args) {
        fahpcbegjwhcpj.kejlmnkgfsfhbq(bridge(kewlwgzrxblseh.class));
        var cards = new LinkedHashMap<Class<? extends wlqmpowqqreyyo>,wlqmpowqqreyyo>();
        ExtraModules.register(cards);
        if (cards.size()!=2) throw new AssertionError(cards.size());
        for (var c:cards.values()) {
            c.mgqoxmzdjoptoj();
            c.updateEnabled();
            if (!c.isEnabled()) throw new AssertionError(c.getId());
            var info = c.eabkrsiqksurjn(vcpaphjctnfutn.ofzlfwzqjsvrwx);
            var options = c.eabkrsiqksurjn(vcpaphjctnfutn.iptutvkhiegjrb);
            String title = c instanceof ExtraModules.CameraCard ? "Freecam" : "Inventory Sort";
            if (!info.getName().equals(title)) throw new AssertionError(info.getName());
            System.out.println(info.getName() + " ready");
            for (var option:options.sqrhvxiqtyarbs()) {
                if (option.getId().equals("freecamKey")) {
                    if (!"KEY_F4".equals(String.valueOf(option.get()))) throw new AssertionError("Wrong default key");
                    var key = (com.moonsworth.lunar.client.muykmylajrcgzz.effhmjhagounra<?>)option;
                    if (key.thnkklpnxkzond().isEmpty()) throw new AssertionError("No toggle handler");
                }
            }
        }
        if (!ExtraModules.sortEnabled() || !ExtraModules.includeHotbar() || ExtraModules.creative()
                || !ExtraModules.disableOnDamage() || ExtraModules.speed()!=1f)
            throw new AssertionError("Defaults");
        var values = new JsonObject();
        values.addProperty("disableOnDamage",false);
        values.addProperty("flightMode","CREATIVE");
        values.addProperty("flightSpeed",2f);
        values.addProperty("includeHotbar",false);
        for (var c:cards.values()) {
            var options = c.eabkrsiqksurjn(vcpaphjctnfutn.iptutvkhiegjrb);
            for (var option:options.sqrhvxiqtyarbs()) {
                if (values.has(option.getId())) option.load(values);
            }
        }
        if (!ExtraModules.creative() || ExtraModules.disableOnDamage() || ExtraModules.speed()!=2f
                || ExtraModules.includeHotbar()) throw new AssertionError("Profile changes");
        System.out.println("PASS native Lunar profile");
    }
}
