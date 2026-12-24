package wayfinder.compat;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wayfinder.BossBars;

// Observe only the rows vanilla renders, including its screen-height cutoff.
@Pseudo
@Mixin(targets="net.minecraft.class_337",remap=false)
abstract class BossOverlay {
    @Inject(method="method_1796",at=@At("HEAD"),require=0,remap=false)
    private void trailstripe$begin(@Coerce Object gui,CallbackInfo ci){
        BossBars.begin(gui);
    }
    @Inject(method="method_1799",
        at=@At("HEAD"),require=0,remap=false)
    private void trailstripe$row(@Coerce Object gui,int x,int y,@Coerce Object boss,CallbackInfo ci){
        BossBars.record(gui,y);
    }
}

@Pseudo
@Mixin(targets="net.minecraft.client.gui.components.BossHealthOverlay",remap=false)
abstract class ModernBossOverlay {
    @Inject(method="extractRenderState",at=@At("HEAD"),require=0,remap=false)
    private void trailstripe$begin(@Coerce Object gui,CallbackInfo ci){
        BossBars.begin(gui);
    }
    @Inject(method="extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V",
        at=@At("HEAD"),require=0,remap=false)
    private void trailstripe$row(@Coerce Object gui,int x,int y,@Coerce Object boss,CallbackInfo ci){
        BossBars.record(gui,y);
    }
}
