package net.gamma_02.less_reduced_debug_info.mixin.client;

import net.gamma_02.less_reduced_debug_info.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DebugRenderer.class)
public class EnableChunkBorderRendering {

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;showOnlyReducedInfo()Z"))
    public boolean redirectShowOnlyReducedInfo(Minecraft instance){
        return !Config.CONFIG.allowChunkBorderRendering() && Minecraft.getInstance().showOnlyReducedInfo();
    }
}
