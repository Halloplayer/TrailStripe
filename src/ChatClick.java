package wayfinder.compat;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wayfinder.Wayfinder;

@Pseudo
@Mixin(targets="net.minecraft.class_437",remap=false)
abstract class ClassicChatClick {
    @Inject(method="method_25430",at=@At("HEAD"),cancellable=true,remap=false)
    private void trailstripe$open(@Coerce Object style,CallbackInfoReturnable<Boolean> ci){
        if(Wayfinder.openLink(style))ci.setReturnValue(true);
    }
}

@Pseudo
@Mixin(targets="net.minecraft.class_408",remap=false)
abstract class RecentChatClick {
    @Inject(method="method_75825",at=@At("HEAD"),cancellable=true,remap=false)
    private void trailstripe$open(@Coerce Object style,boolean shift,CallbackInfoReturnable<Boolean> ci){
        if(Wayfinder.openLink(style))ci.setReturnValue(true);
    }
}

@Pseudo
@Mixin(targets="net.minecraft.client.gui.screens.ChatScreen",remap=false)
abstract class ModernChatClick {
    @Inject(method="handleComponentClicked",at=@At("HEAD"),cancellable=true,remap=false)
    private void trailstripe$open(@Coerce Object style,boolean shift,CallbackInfoReturnable<Boolean> ci){
        if(Wayfinder.openLink(style))ci.setReturnValue(true);
    }
}
