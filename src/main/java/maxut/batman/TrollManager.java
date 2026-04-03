package maxut.batman;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TrollManager {

    private final Batman plugin;
    private final HashMap<UUID, BukkitTask> activeTrolls = new HashMap<>();

    public TrollManager(Batman plugin) {
        this.plugin = plugin;
    }

    public void toggleTroll(Player target, EntityType type, int freq) {
        UUID id = target.getUniqueId();
        if (activeTrolls.containsKey(id)) {
            activeTrolls.get(id).cancel();
            activeTrolls.remove(id);
            target.sendMessage("§aYou feel safe now...");
        } else {
            startTask(target, type, freq);
        }
    }

    private void startTask(Player target, EntityType type, int freq) {
        long baseDelay = (6 - freq) * 100L;
        long randomOffset = ThreadLocalRandom.current().nextLong(-40, 40);
        long delay = Math.max(20, baseDelay + randomOffset);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!target.isOnline() || !activeTrolls.containsKey(target.getUniqueId())) return;

            executeSmartSpawn(target, type);
            startTask(target, type, freq); // Рекурсия
        }, delay);

        activeTrolls.put(target.getUniqueId(), task);
    }

    private void executeSmartSpawn(Player target, EntityType type) {
        Location loc = findSmartLocation(target);
        if (loc == null) return;

        // Проверяем, является ли класс моба наследником летающих существ
        // или просто проверяем конкретно летучую мышь (самый частый случай)
        boolean isFlyer = isFlyingEntity(type);

        if (!isFlyer) {
            loc = findGround(loc);
        }

        loc.getWorld().spawnEntity(loc, type);
    }

    // Добавь этот вспомогательный метод в TrollManager
    private boolean isFlyingEntity(EntityType type) {
        Class<?> entityClass = type.getEntityClass();
        if (entityClass == null) return false;

        // Проверяем, относится ли моб к летающим (Flying) или летучим мышам (Ambient)
        return type == EntityType.BAT ||
                type == EntityType.PHANTOM ||
                type == EntityType.GHAST ||
                type == EntityType.BEE ||
                type == EntityType.BLAZE ||
                type == EntityType.WITHER ||
                type == EntityType.ENDER_DRAGON ||
                type == EntityType.HAPPY_GHAST ||
                type == EntityType.BREEZE;
    }


    private Location findSmartLocation(Player player) {
        World world = player.getWorld();
        Location start = player.getEyeLocation();

        // Генерируем случайный угол за спиной (180 градусов)
        float yaw = player.getLocation().getYaw();
        double randomAngle = Math.toRadians(yaw + 180 + (ThreadLocalRandom.current().nextDouble() * 180 - 90));

        // Вектор направления
        Vector dir = new Vector(-Math.sin(randomAngle), 0, Math.cos(randomAngle)).normalize();

        // Трассировка луча на 5 блоков
        RayTraceResult ray = world.rayTraceBlocks(start, dir, 5.0);

        Location result;
        if (ray != null && ray.getHitBlock() != null) {
            double dist = ray.getHitPosition().distance(start.toVector());
            if (dist < 2.0) return null; // Слишком тесно
            // Отступаем 0.3 блока от стены, чтобы не застрять
            result = ray.getHitPosition().toLocation(world).subtract(dir.multiply(0.3));
        } else {
            // Стен нет, берем ровно 5 блоков
            result = start.clone().add(dir.multiply(5.0));
        }

        return result;
    }

    private Location findGround(Location loc) {
        Location check = loc.clone();
        // Спускаемся вниз до 5 блоков в поисках твердого пола
        for (int i = 0; i < 5; i++) {
            if (check.getBlock().getType().isSolid()) return check.add(0, 1, 0);
            check.subtract(0, 1, 0);
        }
        return loc; // Если пола нет — спавним в воздухе, он упадет сам
    }

    public void stopAll() {
        activeTrolls.values().forEach(BukkitTask::cancel);
        activeTrolls.clear();
    }
    public void cleanupPlayer(java.util.UUID id) {
        BukkitTask task = activeTrolls.remove(id);
        if (task != null) task.cancel();
    }
}