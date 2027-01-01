package com.shadowis.shoverlay.mixin;

import com.mojang.serialization.Dynamic;
import com.shadowis.shoverlay.ShOverlayConfig;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Пропускает ванильное меню бэкапа (BackupConfirmScreen) при входе в мир:
 * предупреждение о несовпадении версии и предупреждение об экспериментальных
 * или изменённых настройках генерации (датапаки/моды). Мир загружается сразу,
 * без создания резервной копии. Несовместимые миры по-прежнему показывают AlertScreen,
 * а подтверждение бэкапа в EditWorldScreen (Optimize World) не затрагивается.
 */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
    @Shadow
    protected abstract void openWorldLoadLevelStem(LevelStorageSource.LevelStorageAccess levelStorageAccess,
                                                   Dynamic<?> dynamic,
                                                   boolean safeMode,
                                                   Runnable runnable);

    @Inject(method = "openWorldCheckVersionCompatibility", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipVersionBackupPrompt(LevelStorageSource.LevelStorageAccess levelStorageAccess,
                                                   LevelSummary levelSummary,
                                                   Dynamic<?> dynamic,
                                                   Runnable runnable,
                                                   CallbackInfo ci) {
        if (!ShOverlayConfig.get().interfaceTweaks().skipWorldBackupPrompt) {
            return;
        }
        if (!levelSummary.isCompatible()) {
            return;
        }
        ci.cancel();
        this.openWorldLoadLevelStem(levelStorageAccess, dynamic, false, runnable);
    }

    @Inject(method = "askForBackup", at = @At("HEAD"), cancellable = true)
    private void shoverlay$skipExperimentalBackupPrompt(LevelStorageSource.LevelStorageAccess levelStorageAccess,
                                                        boolean customized,
                                                        Runnable proceed,
                                                        Runnable cancel,
                                                        CallbackInfo ci) {
        if (!ShOverlayConfig.get().interfaceTweaks().skipWorldBackupPrompt) {
            return;
        }
        ci.cancel();
        proceed.run();
    }
}
