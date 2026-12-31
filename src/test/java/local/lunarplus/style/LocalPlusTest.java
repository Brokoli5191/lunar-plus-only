package local.lunarplus.style;

import com.google.protobuf.UnknownFieldSet;
import com.lunarclient.common.v1.Color;
import com.lunarclient.common.v1.Uuid;
import com.lunarclient.websocket.cosmetic.v2.*;
import local.lunarplus.Preferences;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class LocalPlusTest {
    @TempDir Path temp;

    private Preferences prefs() { return new Preferences(temp.resolve("settings.properties")); }

    @Test void noSyntheticInventoryOrServerPermissions() {
        LoginResponse real = LoginResponse.newBuilder().setRankName("Player").addFavoriteCosmeticIds(33)
                .addLunarPlusFreeCosmeticIds(111).setCosmeticOwnershipVisibilityValue(2)
                .addOwnedCosmetics(OwnedCosmetic.newBuilder().setCosmeticId(33))
                .addOutfits(Outfit.newBuilder().setName("real").addCosmetics(
                        EquippedCosmetic.newBuilder().setCosmeticId(33).setShowOverHelmet(true)))
                .setOutfitTree(OutfitTree.newBuilder().setDefaultOutfitId(Uuid.newBuilder().setLow64(9)))
                .setUnknownFields(UnknownFieldSet.newBuilder().mergeVarintField(999, 43).build()).build();
        LoginResponse shown = LocalPlus.display(real, prefs());
        assertTrue(shown.getPlusColor().getColor() > 0);
        assertEquals(0, shown.getLunarPlusFreeCosmeticIdsCount());
        assertEquals(1, real.getLunarPlusFreeCosmeticIdsCount());
        assertEquals(real.toBuilder().clearLunarPlusFreeCosmeticIds().build(), shown.toBuilder()
                .clearPlusColor().clearLogoColor().clearSelectedLogoColor().clearAvailableLogoColors()
                .clearAvailableLunarPlusColors().build());
    }

    @Test void emptyAccountStaysEmpty() {
        LoginResponse shown = LocalPlus.display(LoginResponse.getDefaultInstance(), prefs());
        assertEquals(0, shown.getOutfitsCount());
        assertEquals(0, shown.getOwnedCosmeticsCount());
        assertFalse(shown.getHasAllCosmeticsFlag());
        assertFalse(shown.getArtistTools());
        assertFalse(shown.getTesterTools());
    }

    @Test void nullAndFailedCallbacksAreNeverReplacedOrRetried() {
        assertNull(LocalPlus.wrap(null));
        AtomicInteger calls = new AtomicInteger();
        LocalPlus.wrap(r -> { assertNull(r); calls.incrementAndGet(); }).run(null);
        assertThrows(IllegalStateException.class, () -> LocalPlus.wrap(r -> {
            calls.incrementAndGet(); throw new IllegalStateException();
        }).run(LoginResponse.getDefaultInstance()));
        assertEquals(2, calls.get());
    }

    @Test void realSubscriberKeepsTheirRankColorsAndGenuineBenefits() {
        Color unique = Color.newBuilder().setColor(123456).build();
        LoginResponse real = LoginResponse.newBuilder().setPlusColor(unique).setSelectedLogoColor(unique)
                .setLogoColor(unique).addAvailableLogoColors(LogoColor.newBuilder().setName("Rank").setColor(unique))
                .addAvailableLunarPlusColors(unique).addLunarPlusFreeCosmeticIds(7).build();
        LoginResponse shown = LocalPlus.display(real, prefs());
        assertEquals(real.getLunarPlusFreeCosmeticIdsList(), shown.getLunarPlusFreeCosmeticIdsList());
        assertEquals(unique, shown.getPlusColor());
        assertEquals(unique, shown.getSelectedLogoColor());
        assertEquals("Rank", shown.getAvailableLogoColors(0).getName());
        assertEquals(shown, LocalPlus.display(shown, prefs()));
    }

    @Test void clothIsScopedToAnExistingItemInOneOutfit() {
        Outfit a = Outfit.newBuilder().setId(Uuid.newBuilder().setHigh64(1).setLow64(2))
                .addCosmetics(EquippedCosmetic.newBuilder().setCosmeticId(123)).build();
        Outfit b = a.toBuilder().setId(Uuid.newBuilder().setLow64(3)).build();
        prefs().cloth("1.2.123", true);
        assertTrue(LocalPlus.withLocalCloth(a, prefs()).getCosmetics(0).getClothCloak());
        assertSame(b, LocalPlus.withLocalCloth(b, prefs()));
        assertEquals(0, LocalPlus.withLocalCloth(a.toBuilder().clearCosmetics().build(), prefs()).getCosmeticsCount());
        prefs().cloth("1.2.123", false);
        assertSame(a, LocalPlus.withLocalCloth(a, prefs()));
    }

    @Test void colorsSurviveRestartAndInvalidSettingsAreIgnored() throws Exception {
        prefs().plus(0x55ffff, true);
        prefs().logo(0xff45d6);
        LoginResponse shown = LocalPlus.display(LoginResponse.getDefaultInstance(), prefs());
        assertEquals(0x55ffff, shown.getPlusColor().getColor());
        assertTrue(shown.getPlusHidden());
        assertEquals(0xff45d6, shown.getLogoColor().getColor());
        Files.write(temp.resolve("settings.properties"), "plus=invalid\nlogo=22".getBytes("UTF-8"));
        assertEquals(0x00e519, LocalPlus.display(LoginResponse.getDefaultInstance(), prefs()).getPlusColor().getColor());
    }
}
