package dev.parapet.qa.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Test runner only. A key registered after the snapshot has no stored default. */
@Mixin(targets = "net.fabricmc.fabric.impl.client.gametest.context.ClientGameTestContextImpl$2", remap = false)
abstract class LateOptionsMixin {
    @Inject(method = "process(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    private void keepLateOption(String id, String current, CallbackInfoReturnable<String> cir) {
        if (cir.getReturnValue() == null) cir.setReturnValue(current);
    }
}
