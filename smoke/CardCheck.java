import local.lunarplus.modules.ExtraModules;
import com.moonsworth.lunar.dqzijtbjmcqnnv.fahpcbegjwhcpj;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.kewlwgzrxblseh;
import com.moonsworth.lunar.client.szqtukmelnhzeu.wlqmpowqqreyyo;
import com.moonsworth.lunar.client.szqtukmelnhzeu.vcpaphjctnfutn;
import com.google.gson.JsonObject;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;

/** Exercise the real Lunar card and option with a stand-in for the Minecraft client. */
public final class CardCheck {
    public static void main(String[] args) {
        var type = kewlwgzrxblseh.class;
        var mock = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p,m,a) -> {
            if (m.getName().equals("toString")) return "Offline client";
            if (m.getName().equals("equals")) return p == a[0];
            if (m.getName().equals("hashCode")) return System.identityHashCode(p);
            if (m.getReturnType() == boolean.class) return false;
            return null;
        });
        fahpcbegjwhcpj.kejlmnkgfsfhbq(type.cast(mock));
        var cards = new LinkedHashMap<Class<? extends wlqmpowqqreyyo>,wlqmpowqqreyyo>();
        ExtraModules.register(cards);
        if (cards.size() != 1) throw new AssertionError(cards.size());
        var card = cards.get(ExtraModules.SortCard.class);
        card.mgqoxmzdjoptoj();
        card.updateEnabled();
        var info = card.eabkrsiqksurjn(vcpaphjctnfutn.ofzlfwzqjsvrwx);
        if (!info.getName().equals("Inventory Sort")) throw new AssertionError(info.getName());
        if (!ExtraModules.sortEnabled() || !ExtraModules.includeHotbar()) throw new AssertionError("Defaults");
        var values = new JsonObject();
        values.addProperty("includeHotbar", false);
        var options = card.eabkrsiqksurjn(vcpaphjctnfutn.iptutvkhiegjrb);
        for (var option : options.sqrhvxiqtyarbs()) {
            if (values.has(option.getId())) option.load(values);
        }
        if (ExtraModules.includeHotbar()) throw new AssertionError("Profile changes");
        System.out.println("PASS native Lunar profile with Inventory Sort only");
    }
}
