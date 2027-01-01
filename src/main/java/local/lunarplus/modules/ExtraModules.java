package local.lunarplus.modules;

import com.moonsworth.lunar.client.muykmylajrcgzz.kipwevwasurnyo;
import com.moonsworth.lunar.client.muykmylajrcgzz.xbypqowvbvnpmq;
import com.moonsworth.lunar.client.muykmylajrcgzz.emvevqbbdjxfxr.uczitbxybbdvxw.zjevyckdhimray;
import com.moonsworth.lunar.client.szqtukmelnhzeu.*;
import java.util.Map;

/** Inventory Sort goes through Lunar's normal module manager and profile. */
public final class ExtraModules {
    private ExtraModules() {}
    private static volatile SortCard sort;

    public static void register(Map<Class<? extends wlqmpowqqreyyo>, wlqmpowqqreyyo> mods) {
        try {
            var card = new SortCard();
            mods.put(SortCard.class, card);
            sort = card;
        } catch (LinkageError | RuntimeException incompatible) {
            System.err.println("[Lunar Plus Only] Inventory Sort unavailable: " + incompatible);
        }
    }

    public static boolean sortEnabled() { return sort != null && sort.isEnabled(); }
    public static boolean includeHotbar() { return sort != null && sort.hotbar.get(); }

    public static final class SortCard extends rryjgwqvmdohei {
        private final xbypqowvbvnpmq hotbar = kipwevwasurnyo.dsjlagujppzzwv("includeHotbar")
                .idivknbtudcgwz("Include Hotbar").vehsviagshylel(true).zvzeihefyehshp();
        public SortCard() { super(true); }
        @Override public String getId() { return "PLUS_INVENTORY_SORT"; }

        // Lunar's compiler generated the parent method as a synthetic bridge.
        @Override public com.moonsworth.lunar.client.qbfqnlouylhzcp.moumpdmdjjakrg ysmuvtizqroheq() {
            return this.itnbcxffziouxs();
        }
        @Override protected yjyxzioyjhaefa fwmntxculehgyp() {
            return new yjyxzioyjhaefa.aoksjtfxvhabgm()
                    .khrbyksuuqkytp(() -> "Inventory Sort")
                    .vjrdvhnmfszkgt(() -> "Middle-click a player inventory slot to sort stacks alphabetically.")
                    .bccebrgbxajdvn(ksgosktpkefgzu.yjsoxvfgimndip).huhljojrybicrn(this);
        }
        @Override public void kpuhbstizxdrbq(zjevyckdhimray ui) { ui.jqhuobovrtjnts(hotbar); }
    }
}
