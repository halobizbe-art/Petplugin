package vn.petsystem;

import java.io.File;
import java.io.IOException;
import java.util.*;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class PetManager {
    private final PetSystemPlugin plugin;
    private final Map<UUID, PetRecord> pets = new LinkedHashMap<>();
    private final Map<UUID, UUID> activeByOwner = new HashMap<>();
    private final Map<UUID, UUID> entityByPet = new HashMap<>();
    private final NamespacedKey petKey;
    private final File file;
    private YamlConfiguration data;
    private BukkitTask task;

    public PetManager(PetSystemPlugin plugin) {
        this.plugin=plugin; this.petKey=new NamespacedKey(plugin,"pet-id");
        this.file=new File(plugin.getDataFolder(),"pets.yml"); load();
    }
    private void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        data=YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root=data.getConfigurationSection("pets");
        if (root==null) return;
        for (String key:root.getKeys(false)) try {
            ConfigurationSection s=root.getConfigurationSection(key); if(s==null) continue;
            UUID id=UUID.fromString(key), owner=UUID.fromString(s.getString("owner"));
            EntityType type=EntityType.valueOf(s.getString("entity-type"));
            pets.put(id,new PetRecord(id,owner,type,s.getString("name",type.name()),s.getInt("level",1),s.getInt("exp"),s.getInt("scale-upgrade"),s.getBoolean("baby")));
        } catch(Exception ex) { plugin.getLogger().warning("Bo qua du lieu PET loi: "+key); }
    }
    public void save() {
        data.set("pets",null);
        for(PetRecord p:pets.values()) {
            String path="pets."+p.id;
            data.set(path+".owner",p.owner.toString()); data.set(path+".entity-type",p.type.name());
            data.set(path+".name",p.name); data.set(path+".level",p.level); data.set(path+".exp",p.exp);
            data.set(path+".scale-upgrade",p.scaleUpgrade); data.set(path+".baby",p.baby);
        }
        try { data.save(file); } catch(IOException e) { plugin.getLogger().severe("Khong the luu pets.yml: "+e.getMessage()); }
    }
    public Collection<PetRecord> owned(UUID owner) { return pets.values().stream().filter(p->p.owner.equals(owner)).toList(); }
    public PetRecord get(UUID id) { return pets.get(id); }
    public int maxOwned() { return plugin.getConfig().getInt("settings.max-owned-pets",50); }
    public boolean add(Player owner, Entity entity) {
        if (owned(owner.getUniqueId()).size()>=maxOwned()) return false;
        UUID id=UUID.randomUUID(); EntityType type=entity.getType();
        boolean baby=plugin.getConfig().getBoolean("settings.baby-by-default",true) && entity instanceof Ageable;
        PetRecord p=new PetRecord(id,owner.getUniqueId(),type,type.name().toLowerCase(Locale.ROOT),1,0,0,baby);
        pets.put(id,p); entity.remove(); save(); return true;
    }
    public boolean summon(Player owner, PetRecord p) {
        if (!p.owner.equals(owner.getUniqueId())) return false;
        recall(owner.getUniqueId());
        Entity spawned=owner.getWorld().spawnEntity(owner.getLocation().add(1,0,0),p.type);
        if (!(spawned instanceof Mob mob)) { spawned.remove(); return false; }
        mob.setInvulnerable(true); mob.setPersistent(true); mob.setCanPickupItems(false); mob.setRemoveWhenFarAway(false);
        mob.getPersistentDataContainer().set(petKey,PersistentDataType.STRING,p.id.toString());
        if (mob instanceof Ageable ageable) { if(p.baby) ageable.setBaby(); else ageable.setAdult(); }
        mob.setCustomName(ChatColor.translateAlternateColorCodes('&',"&e"+p.name+" &7Lv."+p.level)); mob.setCustomNameVisible(true);
        applyScale(mob,p);
        activeByOwner.put(owner.getUniqueId(),p.id); entityByPet.put(p.id,mob.getUniqueId());
        return true;
    }
    private void applyScale(Mob mob, PetRecord p) {
        List<String> allowed=plugin.getConfig().getStringList("scale-entities");
        if (!allowed.contains(p.type.name())) return;
        try {
            var attribute=mob.getAttribute(Attribute.SCALE);
            if(attribute==null) return;
            double base=plugin.getConfig().getDouble("settings.scale-base",0.5);
            double step=plugin.getConfig().getDouble("settings.scale-per-upgrade",0.05);
            double max=plugin.getConfig().getDouble("settings.scale-max",2.5);
            attribute.setBaseValue(Math.max(0.1,Math.min(max,base+p.scaleUpgrade*step)));
        } catch (Throwable ignored) { plugin.getLogger().fine("Scale khong duoc ho tro boi "+p.type); }
    }
    public void recall(UUID owner) {
        UUID pet=activeByOwner.remove(owner); if(pet==null)return;
        UUID entity=entityByPet.remove(pet); if(entity==null)return;
        Entity e=Bukkit.getEntity(entity); if(e!=null)e.remove();
    }
    public boolean rename(Player owner, UUID id, String name) {
        PetRecord p=pets.get(id); if(p==null||!p.owner.equals(owner.getUniqueId()))return false;
        p.name=name; save(); UUID entity=entityByPet.get(id); Entity e=entity==null?null:Bukkit.getEntity(entity);
        if(e!=null)e.setCustomName(ChatColor.translateAlternateColorCodes('&',"&e"+name+" &7Lv."+p.level)); return true;
    }
    public boolean upgrade(Player owner, UUID id) {
        PetRecord p=pets.get(id); if(p==null||!p.owner.equals(owner.getUniqueId()))return false;
        int max=plugin.getConfig().getInt("settings.upgrade-max",40); if(p.scaleUpgrade>=max)return false;
        p.scaleUpgrade++; save(); UUID entity=entityByPet.get(id); Entity e=entity==null?null:Bukkit.getEntity(entity);
        if(e instanceof Mob mob) applyScale(mob,p); return true;
    }
    public void start() {
        task=Bukkit.getScheduler().runTaskTimer(plugin,()->{
            for(var entry:new ArrayList<>(activeByOwner.entrySet())) {
                Player owner=Bukkit.getPlayer(entry.getKey()); UUID petId=entry.getValue(); UUID entityId=entityByPet.get(petId);
                Entity e=entityId==null?null:Bukkit.getEntity(entityId);
                if(owner==null||!owner.isOnline()||e==null||!e.isValid()) { if(e!=null)e.remove(); activeByOwner.remove(entry.getKey()); entityByPet.remove(petId); continue; }
                if(e.getWorld().equals(owner.getWorld()) && e.getLocation().distanceSquared(owner.getLocation())>25) {
                    Location target=owner.getLocation().clone().add(owner.getLocation().getDirection().multiply(-1));
                    if(e.getLocation().distanceSquared(owner.getLocation())>144) e.teleport(target);
                    else if(e instanceof Mob mob) { Vector v=owner.getLocation().toVector().subtract(e.getLocation().toVector()).normalize().multiply(0.20); mob.setVelocity(v.setY(Math.min(0.25,Math.max(0.02,v.getY()+0.08)))); }
                }
            }
        },20L,10L);
        Bukkit.getScheduler().runTaskTimer(plugin,()->{
            for(UUID petId:entityByPet.keySet()) { PetRecord p=pets.get(petId); if(p!=null) { p.exp+=plugin.getConfig().getInt("settings.exp-per-minute",2); int needed=plugin.getConfig().getInt("settings.exp-per-level",100); while(p.exp>=needed){p.exp-=needed;p.level++;} } }
            save();
        },1200L,1200L);
    }
    public void shutdown() { if(task!=null)task.cancel(); for(UUID owner:new ArrayList<>(activeByOwner.keySet()))recall(owner); save(); }
    public NamespacedKey petKey(){return petKey;}
}
