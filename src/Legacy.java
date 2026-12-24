package wayfinder.compat;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The user's local backport registered both callbacks in this one method.
@Pseudo
@Mixin(targets="com.example.maplocator.MapLocatorClient",remap=false)
abstract class Legacy {
    @Inject(method="onInitializeClient()V",at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void wayfinder$avoidDuplicateHud(CallbackInfo ci){
        if(FabricLoader.getInstance().getModContainer("map-locator")
          .map(c->c.getMetadata().getVersion().getFriendlyString().equals("1.2.0+mc1.21.4.local1")).orElse(false))
            ci.cancel();
    }
}
