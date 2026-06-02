package net.gamma_02.less_reduced_debug_info.mixin.client;

import net.gamma_02.less_reduced_debug_info.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.Minecraft;

@Mixin(EntityRenderDispatcher.class)
public class EnableHitboxRendering {

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;showOnlyReducedInfo()Z"))
    public boolean renderHitboxes(Minecraft instance){
        return !Config.CONFIG.allowHitboxRendering() && Minecraft.getInstance().showOnlyReducedInfo();
    }
}
