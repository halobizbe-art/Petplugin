package vn.petsystem;

import org.bukkit.plugin.java.JavaPlugin;

public final class PetSystemPlugin extends JavaPlugin {
    private PetManager manager;
    @Override public void onEnable() {
        saveDefaultConfig();
        manager = new PetManager(this);
        getServer().getPluginManager().registerEvents(new PetListener(this, manager), this);
        getCommand("pet").setExecutor(new PetCommand(this, manager));
        manager.start();
        getLogger().info("PetSystem enabled.");
    }
    @Override public void onDisable() { if (manager != null) manager.shutdown(); }
    public PetManager manager() { return manager; }
}
