package wayfinder.compat;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;

public final class LegacyPlugin implements IMixinConfigPlugin {
    public void onLoad(String pkg){}
    public String getRefMapperConfig(){return null;}
    public boolean shouldApplyMixin(String target,String mixin){return true;}
    public void acceptTargets(Set<String> mine,Set<String> others){}
    public List<String> getMixins(){
        var loader=FabricLoader.getInstance();
        String version=loader.getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
        String overlay=version.startsWith("1.21.")?"BossOverlay":"ModernBossOverlay";
        String chat=version.equals("1.21.11")?"RecentChatClick":version.startsWith("1.21.")?"ClassicChatClick":"ModernChatClick";
        return loader.getModContainer("map-locator")
          .filter(c->c.getMetadata().getVersion().getFriendlyString().equals("1.2.0+mc1.21.4.local1")).isPresent()
          ?List.of(overlay,chat,"Legacy"):List.of(overlay,chat);
    }
    public void preApply(String target,ClassNode node,String name,IMixinInfo info){}
    public void postApply(String target,ClassNode node,String name,IMixinInfo info){}
}
