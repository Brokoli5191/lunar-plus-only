package probe;

import com.google.protobuf.Message;
import com.google.protobuf.RpcChannel;
import com.lunarclient.common.v1.Color;
import com.lunarclient.common.v1.Uuid;
import com.lunarclient.websocket.cosmetic.v2.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Runs with the actual Lunar stubs after Fabric has applied the packaged mixins. No network or player account. */
public final class WardrobeProbe {
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void run() {
        Uuid id = Uuid.newBuilder().setHigh64(7).setLow64(9).build();
        EquippedCosmetic cape = EquippedCosmetic.newBuilder().setCosmeticId(42).setShowOverChestplate(true).build();
        EquippedCosmetic hat = EquippedCosmetic.newBuilder().setCosmeticId(81).setHatHeightOffset(0.5f).build();
        Outfit start = Outfit.newBuilder().setId(id).setName("real").addCosmetics(hat).build();
        OutfitTree active = OutfitTree.newBuilder().setDefaultOutfitId(id).build();
        LoginResponse account = LoginResponse.newBuilder().setOutfitTree(active).addOutfits(start)
                .addOwnedCosmetics(OwnedCosmetic.newBuilder().setCosmeticId(42))
                .addOwnedCosmetics(OwnedCosmetic.newBuilder().setCosmeticId(81))
                .addFavoriteCosmeticIds(81).addLunarPlusFreeCosmeticIds(999)
                .setCosmeticOwnershipVisibilityValue(1).build();
        AtomicReference<LoginResponse> server = new AtomicReference<>(account);
        List<Message> sent = new ArrayList<>();
        RpcChannel mock = (method, controller, request, prototype, reply) -> {
            sent.add(request);
            if (request instanceof LoginRequest) reply.run(server.get());
            else if (request instanceof UpdateOutfitRequest) {
                Outfit saved = ((UpdateOutfitRequest) request).getOutfit();
                server.set(server.get().toBuilder().setOutfits(0, saved).build());
                reply.run(UpdateOutfitResponse.newBuilder().setOutfit(saved)
                        .setStatus(UpdateOutfitResponse.Status.STATUS_OK).build());
            } else reply.run(prototype);
        };
        CosmeticService.Interface api = CosmeticService.newStub(mock);
        AtomicReference<LoginResponse> screen = new AtomicReference<>();
        api.login(null, LoginRequest.getDefaultInstance(), screen::set);
        LoginResponse shown = screen.get();
        check(sent.size() == 1 && sent.get(0) instanceof LoginRequest, "login was replaced");
        check(shown.getOwnedCosmeticsList().equals(account.getOwnedCosmeticsList()), "inventory changed");
        check(shown.getOutfitsList().equals(account.getOutfitsList()), "outfits changed");
        check(shown.getOutfitTree().equals(active) && shown.getFavoriteCosmeticIdsList().equals(List.of(81)), "selection");
        check(shown.getCosmeticOwnershipVisibilityValue() == 1, "privacy changed");
        check(!shown.getHasAllCosmeticsFlag() && !shown.getArtistTools() && !shown.getTesterTools(), "extra permissions");
        check(shown.getLunarPlusFreeCosmeticIdsCount() == 0, "rotation");
        check(shown.getPlusColor().getColor() > 0 && shown.getAvailableLunarPlusColorsCount() == 19, "Plus colors");
        System.out.println("PASS server inventory, favorites, selected outfit, privacy, no extra items");

        sent.clear();
        Outfit updated = start.toBuilder().addCosmetics(cape).build();
        Outfit physics = updated.toBuilder().setCosmetics(1, cape.toBuilder().setClothCloak(true)).build();
        AtomicReference<UpdateOutfitResponse> accepted = new AtomicReference<>();
        api.updateOutfit(null, UpdateOutfitRequest.newBuilder().setOutfit(physics).build(), accepted::set);
        check(sent.size() == 1 && ((UpdateOutfitRequest) sent.get(0)).getOutfit().equals(updated), "server outfit");
        check(accepted.get().getOutfit().equals(physics), "client cloth rendering flag");
        SelectOutfitRequest selection = SelectOutfitRequest.newBuilder().setOutfitTree(active).build();
        api.selectOutfit(null, selection, r -> {});
        check(sent.size() == 2 && sent.get(1).equals(selection), "outfit selection not forwarded");
        api.login(null, LoginRequest.getDefaultInstance(), screen::set);
        check(screen.get().getOutfits(0).equals(physics), "cloth on reconnect");
        api.updateOutfit(null, UpdateOutfitRequest.newBuilder().setOutfit(updated).build(), accepted::set);
        check(accepted.get().getOutfit().equals(updated), "cloth not disabled");
        System.out.println("PASS equipped cape and outfit selection reach mock server, cloth stays local and toggles off");

        sent.clear();
        api.createOutfit(null, CreateOutfitRequest.getDefaultInstance(), r -> {});
        api.deleteOutfit(null, DeleteOutfitRequest.getDefaultInstance(), r -> {});
        api.favoriteCosmetic(null, FavoriteCosmeticRequest.getDefaultInstance(), r -> {});
        api.unfavoriteCosmetic(null, UnfavoriteCosmeticRequest.getDefaultInstance(), r -> {});
        api.loadTabLogos(null, LoadTabLogosRequest.getDefaultInstance(), r -> {});
        api.setCosmeticOwnershipVisibility(null, SetCosmeticOwnershipVisibilityRequest.getDefaultInstance(), r -> {});
        check(sent.size() == 6, "normal requests swallowed");
        System.out.println("PASS create, delete, favorites, tab logos and visibility go to mock server");
        sent.clear();
        Color plus = Color.newBuilder().setColor(0x55ffff).build();
        Color logo = Color.newBuilder().setColor(0xffffff).build();
        api.updateLunarPlusColor(null, UpdateLunarPlusColorRequest.newBuilder().setPlusColor(plus).setPlusHidden(true).build(), r -> {});
        api.updateLogoColor(null, UpdateLogoColorRequest.newBuilder().setLogoColor(logo).build(), r -> {});
        check(sent.isEmpty(), "local display settings sent");
        api.login(null, LoginRequest.getDefaultInstance(), screen::set);
        check(screen.get().getPlusHidden() && screen.get().getPlusColor().equals(plus), "Plus settings");
        check(screen.get().getSelectedLogoColor().equals(logo), "logo setting");
        System.out.println("PASS colors and visibility of the Plus icon are local");
        server.set(account.toBuilder().setPlusColor(plus).build());
        api.login(null, LoginRequest.getDefaultInstance(), screen::set);
        api.updateOutfit(null, UpdateOutfitRequest.newBuilder().setOutfit(physics).build(), accepted::set);
        check(server.get().getOutfits(0).equals(physics), "real subscriptions should retain server physics");
        System.out.println("PASS an existing account subscription retains its own cloth handling");
    }
}
