package maxut.batman;

import org.bukkit.plugin.java.JavaPlugin;

public final class Batman extends JavaPlugin {

    private TrollManager trollManager;

    @Override
    public void onEnable() {
        this.trollManager = new TrollManager(this);

        BatmanCommand cmd = new BatmanCommand(this);
        getCommand("batman").setExecutor(cmd);
        getCommand("batman").setTabCompleter(cmd); // Добавляем подсказки

        getServer().getPluginManager().registerEvents(new PlayerQuitListener(trollManager), this);

        getLogger().info("Batman Plugin Ready.");
    }

    @Override
    public void onDisable() {
        trollManager.stopAll(); // Выключаем всех при рестарте
    }

    public TrollManager getTrollManager() {
        return trollManager;
    }
}
