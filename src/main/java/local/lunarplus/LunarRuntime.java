package local.lunarplus;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import java.util.List;
import java.util.Set;

/** Select the protobuf layout without loading the target ahead of Mixin. */
public final class LunarRuntime implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        ClassLoader loader = LunarRuntime.class.getClassLoader();
        if (loader.getResource("com/lunarclient/websocket/cosmetic/v2/LoginResponseOrBuilder.class") == null)
            return false;
        boolean relocated = loader.getResource("com/moonsworth/lunar/libs/protobuf/RpcCallback.class") != null;
        return relocated == mixin.startsWith("local.lunarplus.alternate.");
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
