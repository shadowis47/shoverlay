package com.shadowis.shoverlay.compat;

import com.shadowis.shoverlay.ShOverlayConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Точка входа Mod Menu. Загружается только самим Mod Menu (entrypoint "modmenu"),
 * поэтому при отсутствии Mod Menu класс не используется и мод работает как обычно.
 */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ShOverlayConfigScreen::new;
    }
}
