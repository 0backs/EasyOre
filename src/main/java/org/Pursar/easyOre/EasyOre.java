package org.Pursar.easyOre;

import org.Pursar.easyOre.listener.PlayerListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class EasyOre extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getLogger().info("플러그인이 활성화 되었습니다.");
    }

    @Override
    public void onDisable() {
        getLogger().info("플러그인이 비활성화 되었습니다.");
    }
}
