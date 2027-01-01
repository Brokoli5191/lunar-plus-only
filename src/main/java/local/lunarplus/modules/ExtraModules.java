package local.lunarplus.modules;

import com.moonsworth.lunar.client.muykmylajrcgzz.*;
import com.moonsworth.lunar.client.muykmylajrcgzz.emvevqbbdjxfxr.uczitbxybbdvxw.zjevyckdhimray;
import com.moonsworth.lunar.client.szqtukmelnhzeu.*;
import com.moonsworth.lunar.dqzijtbjmcqnnv.sjijmguhcnryvq.qpfgpgrqdtskzu;
import local.lunarplus.camera.FreeCamera;
import java.util.Map;

/** Extra cards go through the same module manager, profile and keybind UI as Fog. */
public final class ExtraModules {
    private ExtraModules() {}
    private static volatile CameraCard camera;
    private static volatile SortCard sort;

    public static void register(Map<Class<? extends wlqmpowqqreyyo>, wlqmpowqqreyyo> mods) {
        try {
            var c = new CameraCard();
            var s = new SortCard();
            mods.put(CameraCard.class, c);
            mods.put(SortCard.class, s);
            camera = c;
            sort = s;
        } catch (LinkageError | RuntimeException incompatible) {
            System.err.println("[Lunar Plus Only] Extra modules unavailable: " + incompatible);
        }
    }

    public static boolean cameraEnabled() { return camera != null && camera.isEnabled(); }
    public static boolean creative() { return camera != null && camera.flight.get() == Flight.CREATIVE; }
    public static boolean disableOnDamage() { return camera == null || camera.damage.get(); }
    public static float speed() { return camera == null ? 1f : camera.speed.get(); }
    public static boolean sortEnabled() { return sort != null && sort.isEnabled(); }
    public static boolean includeHotbar() { return sort != null && sort.hotbar.get(); }

    public enum Flight implements zjwodbnplscerm {
        DEFAULT("Default"), CREATIVE("Creative");
        private final String label;
        Flight(String label) { this.label = label; }
        public String id() { return name(); }
        @Override public String toString() { return label; }
    }

    private abstract static class Card extends rryjgwqvmdohei {
        Card() { super(true); }
        // Lunar's compiler generated the parent method as a synthetic bridge.
        @Override public com.moonsworth.lunar.client.qbfqnlouylhzcp.moumpdmdjjakrg ysmuvtizqroheq() {
            return this.itnbcxffziouxs();
        }
        abstract String title();
        abstract String description();
        @Override protected yjyxzioyjhaefa fwmntxculehgyp() {
            return new yjyxzioyjhaefa.aoksjtfxvhabgm()
                    .khrbyksuuqkytp(this::title).vjrdvhnmfszkgt(this::description)
                    .bccebrgbxajdvn(ksgosktpkefgzu.yjsoxvfgimndip).huhljojrybicrn(this);
        }
    }

    public static final class CameraCard extends Card {
        private final wdsjuweixzradp bind = kipwevwasurnyo.opvjeoyqrhfqnm("freecamKey")
                .idivknbtudcgwz("Toggle Freecam").lcycbpuczyfwlb(qpfgpgrqdtskzu.KEY_F4).zvzeihefyehshp();
        private final mptyhmccliabmt<Flight> flight = kipwevwasurnyo.wkelbfqedvptfg("flightMode", Flight.DEFAULT)
                .idivknbtudcgwz("Flight Mode").zvzeihefyehshp();
        private final bliqayoonqoiaz speed = kipwevwasurnyo.lzxdyrcyiepvqb("flightSpeed")
                .idivknbtudcgwz("Flight Speed").cjnflymtxnygzm(1f).smqzettftuwndc(0.1f, 4f).zvzeihefyehshp();
        private final xbypqowvbvnpmq damage = kipwevwasurnyo.dsjlagujppzzwv("disableOnDamage")
                .idivknbtudcgwz("Disable on Damage").vehsviagshylel(true).zvzeihefyehshp();
        public CameraCard() {
            bind.ujzklwccxulflj(() -> { if (isEnabled() && this == camera) FreeCamera.toggle(); });
        }
        @Override public String getId() { return "PLUS_FREECAM"; }
        @Override String title() { return "Freecam"; }
        @Override String description() { return "Fly a detached camera. Exit to first person. Use only where allowed."; }
        @Override public void kpuhbstizxdrbq(zjevyckdhimray ui) {
            ui.jqhuobovrtjnts(bind);
            ui.jqhuobovrtjnts(flight);
            ui.jqhuobovrtjnts(speed);
            ui.jqhuobovrtjnts(damage);
        }
    }

    public static final class SortCard extends Card {
        private final xbypqowvbvnpmq hotbar = kipwevwasurnyo.dsjlagujppzzwv("includeHotbar")
                .idivknbtudcgwz("Include Hotbar").vehsviagshylel(true).zvzeihefyehshp();
        @Override public String getId() { return "PLUS_INVENTORY_SORT"; }
        @Override String title() { return "Inventory Sort"; }
        @Override String description() { return "Middle-click a player inventory slot to sort stacks alphabetically."; }
        @Override public void kpuhbstizxdrbq(zjevyckdhimray ui) { ui.jqhuobovrtjnts(hotbar); }
    }
}
