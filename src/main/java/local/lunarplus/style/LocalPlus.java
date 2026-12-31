package local.lunarplus.style;

import com.google.protobuf.RpcCallback;
import com.lunarclient.common.v1.Color;
import com.lunarclient.websocket.cosmetic.v2.LoginResponse;
import com.lunarclient.websocket.cosmetic.v2.LogoColor;
import com.lunarclient.websocket.cosmetic.v2.Outfit;
import com.lunarclient.websocket.cosmetic.v2.EquippedCosmetic;
import com.lunarclient.websocket.cosmetic.v2.UpdateOutfitRequest;
import com.lunarclient.websocket.cosmetic.v2.UpdateOutfitResponse;
import local.lunarplus.Preferences;
import java.util.LinkedHashMap;
import java.util.Map;

/** Display preferences applied to an actual wardrobe response on Lunar's callback thread. */
public final class LocalPlus {
    // Color order from prometheusreengineering/lunar v2.3.1, LunarPlus.java (AGPL-3.0-or-later).
    private static final int[] COLORS = {
        0x00E519, 0xFFFF55, 0x55FFFF, 0xFFAA00, 0x5555FF, 0xFF55FF, 0x00AAAA, 0x008000, 0xFD349C, 0xBC243C,
        0xFFFFFF, 0xC4FC18, 0x111174, 0xFC3D03, 0xFF8AFF, 0x7B68EE, 0xFFD700, 0x20B2AA, 0xFF6347
    };
    private static final int PINK = 0xff45d6, WHITE = 0xffffff;
    // The game can create a fresh stub for each action. Share the most recent wardrobe's display mode.
    private static volatile boolean localCloth;
    private LocalPlus() {}

    public static RpcCallback<LoginResponse> wrap(RpcCallback<LoginResponse> original) {
        if (original == null) return null;
        localCloth = false;
        return response -> {
            LoginResponse shown = response;
            if (response != null) {
                try {
                    shown = display(response, Preferences.LOCAL);
                    localCloth = response.getPlusColor().getColor() <= 0;
                } catch (RuntimeException | LinkageError incompatible) {
                    System.err.println("[Lunar Plus Only] Using Lunar's original wardrobe. Colors unavailable.");
                }
            }
            // Never catch callback failures here. Retrying would process the same inventory twice.
            original.run(shown);
        };
    }

    private static Color color(int rgb) {
        return Color.newBuilder().setColor(rgb).build();
    }

    private static LogoColor logo(String name, int rgb) {
        return LogoColor.newBuilder().setName(name).setColor(color(rgb)).build();
    }

    public static LoginResponse display(LoginResponse real, Preferences preferences) {
        // Keep ownership, expiration dates, favorites, outfits, ranks and unknown fields from Lunar.
        LoginResponse.Builder result = real.toBuilder();
        int realPlus = real.getPlusColor().getColor();
        // A local Plus indicator must not add the subscriber rotation to a regular wardrobe.
        if (realPlus <= 0) {
            result.clearLunarPlusFreeCosmeticIds();
            for (int i = 0; i < real.getOutfitsCount(); i++) {
                Outfit outfit = real.getOutfits(i);
                Outfit shown = withLocalCloth(outfit, preferences);
                if (shown != outfit) result.setOutfits(i, shown);
            }
        }

        Map<Integer, Color> colors = new LinkedHashMap<>();
        for (int rgb : COLORS) colors.put(rgb, color(rgb));
        for (Color c : real.getAvailableLunarPlusColorsList()) colors.put(c.getColor(), c);
        int requested = preferences.color("plus");
        Color plus = requested > 0 ? colors.get(requested) : null;
        if (plus == null) plus = realPlus > 0 ? real.getPlusColor() : colors.get(COLORS[0]);
        result.setPlusColor(plus).setPlusHidden(preferences.hidden(real.getPlusHidden()))
                .clearAvailableLunarPlusColors().addAllAvailableLunarPlusColors(colors.values());

        Map<Integer, LogoColor> logos = new LinkedHashMap<>();
        for (LogoColor current : real.getAvailableLogoColorsList()) logos.put(current.getColor().getColor(), current);
        logos.putIfAbsent(PINK, logo("Lunar+", PINK));
        logos.putIfAbsent(WHITE, logo("Default", WHITE));
        result.clearAvailableLogoColors().addAllAvailableLogoColors(logos.values());
        LogoColor selected = logos.get(preferences.color("logo"));
        if (selected != null) {
            result.setLogoColor(selected.getColor()).setSelectedLogoColor(selected.getColor());
        } else if (!real.hasSelectedLogoColor() && !real.hasLogoColor()) {
            result.setLogoColor(color(PINK)).setSelectedLogoColor(color(PINK));
        }
        return result.build();
    }

    private static String key(Outfit outfit, EquippedCosmetic item) {
        return Long.toHexString(outfit.getId().getHigh64()) + "." +
                Long.toHexString(outfit.getId().getLow64()) + "." + item.getCosmeticId();
    }

    // Apply preferences only to items already present on the server's outfit.
    static Outfit withLocalCloth(Outfit outfit, Preferences prefs) {
        Outfit.Builder edited = null;
        for (int i = 0; i < outfit.getCosmeticsCount(); i++) {
            EquippedCosmetic item = outfit.getCosmetics(i);
            if (!item.getClothCloak() && prefs.cloth(key(outfit, item))) {
                if (edited == null) edited = outfit.toBuilder();
                edited.setCosmetics(i, item.toBuilder().setClothCloak(true));
            }
        }
        return edited == null ? outfit : edited.build();
    }

    /** Keep the original request, including every equipped item, except for local-only cape physics. */
    public static UpdateOutfitRequest outgoing(UpdateOutfitRequest request) {
        if (!localCloth || request == null || !request.hasOutfit()) return request;
        Outfit outfit = request.getOutfit();
        Outfit.Builder edited = null;
        for (int i = 0; i < outfit.getCosmeticsCount(); i++) {
            EquippedCosmetic item = outfit.getCosmetics(i);
            Preferences.LOCAL.cloth(key(outfit, item), item.getClothCloak());
            if (item.getClothCloak()) {
                if (edited == null) edited = outfit.toBuilder();
                edited.setCosmetics(i, item.toBuilder().clearClothCloak());
            }
        }
        return edited == null ? request : request.toBuilder().setOutfit(edited).build();
    }

    public static RpcCallback<UpdateOutfitResponse> afterSave(RpcCallback<UpdateOutfitResponse> callback) {
        if (callback == null || !localCloth) return callback;
        return result -> {
            UpdateOutfitResponse shown = result;
            if (result != null && result.hasOutfit() && result.getStatus() == UpdateOutfitResponse.Status.STATUS_OK) {
                Outfit outfit = withLocalCloth(result.getOutfit(), Preferences.LOCAL);
                if (outfit != result.getOutfit()) shown = result.toBuilder().setOutfit(outfit).build();
            }
            callback.run(shown);
        };
    }
}
