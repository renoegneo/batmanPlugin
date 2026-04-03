package maxut.batman;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final TrollManager trollManager;

    public PlayerQuitListener(TrollManager trollManager) {
        this.trollManager = trollManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        trollManager.cleanupPlayer(event.getPlayer().getUniqueId());
    }
}