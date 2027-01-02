package com.shadowis.shoverlay.mixin;

import com.shadowis.shoverlay.ShOverlayReferenceManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Временно выключает фоновую музыку Minecraft, пока в оверлее референсов
 * показано видео: текущий трек останавливается, а новые не запускаются.
 * Настройки и ползунки Minecraft при этом не изменяются.
 */
@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
    @Shadow
    private SoundInstance currentMusic;

    @Shadow
    public abstract void stopPlaying();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void shoverlay$muteMusicForVideo(CallbackInfo ci) {
        if (!ShOverlayReferenceManager.shouldMuteMusic()) {
            return;
        }
        if (this.currentMusic != null) {
            this.stopPlaying();
        }
        ci.cancel();
    }
}
