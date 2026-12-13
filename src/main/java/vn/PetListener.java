package vn.petsystem;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class PetListener implements Listener {
    private final PetSystemPlugin plugin; private final PetManager manager;
    public PetListener(PetSystemPlugin plugin,PetManager manager){this.plugin=plugin;this.manager=manager;}
    public ItemStack captureItem(){
        Material mat=Material.matchMaterial(plugin.getConfig().getString("settings.capture-item","LEAD")); if(mat==null)mat=Material.LEAD;
        ItemStack item=new ItemStack(mat); ItemMeta meta=item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',plugin.getConfig().getString("settings.capture-item-name","&aLong thu phuc")));
        meta.setLore(java.util.List.of(ChatColor.translateAlternateColorCodes('&',plugin.getConfig().getString("settings.capture-item-lore","&7Thu phuc dong vat"))));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin,"capture-token"),PersistentDataType.BYTE,(byte)1); item.setItemMeta(meta); return item;
    }
    @EventHandler public void onInteract(PlayerInteractEntityEvent e){
        if(!(e.getRightClicked() instanceof Animals animal))return;
        ItemStack hand=e.getHand()==org.bukkit.inventory.EquipmentSlot.HAND?e.getPlayer().getInventory().getItemInMainHand():e.getPlayer().getInventory().getItemInOffHand();
        if(hand==null||!hand.hasItemMeta())return;
        Byte token=hand.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin,"capture-token"),PersistentDataType.BYTE);
        if(token==null)return;
        e.setCancelled(true);
        if(manager.add(e.getPlayer(),animal)){ if(hand.getAmount()>1)hand.setAmount(hand.getAmount()-1); else e.getPlayer().getInventory().setItem(e.getHand(),null); e.getPlayer().sendMessage(ChatColor.GREEN+"Da thu phuc "+animal.getType().name()+"! Dung /pet de xem PET."); }
        else e.getPlayer().sendMessage(ChatColor.RED+"Bo suu tap PET da day.");
    }
    @EventHandler public void onMenuClick(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player player))return;
        if(!ChatColor.stripColor(e.getView().getTitle()).equals("Bo suu tap PET"))return;
        e.setCancelled(true);
        int slot=e.getRawSlot();
        if(slot==49){manager.recall(player.getUniqueId());player.sendMessage(ChatColor.GREEN+"Da thu hoi PET.");player.closeInventory();return;}
        if(slot<0||slot>=45)return;
        java.util.List<PetRecord> list=new java.util.ArrayList<>(manager.owned(player.getUniqueId()));
        if(slot>=list.size())return;
        PetRecord pet=list.get(slot);
        if(manager.summon(player,pet)){player.sendMessage(ChatColor.GREEN+"Da trieu hoi "+pet.name+"!");player.closeInventory();}
        else player.sendMessage(ChatColor.RED+"Khong the trieu hoi PET nay.");
    }
    @EventHandler public void onQuit(PlayerQuitEvent e){manager.recall(e.getPlayer().getUniqueId());}
    @EventHandler public void protectPet(EntityDamageEvent e){ if(e.getEntity().getPersistentDataContainer().has(manager.petKey(),PersistentDataType.STRING))e.setCancelled(true); }
    @EventHandler public void protectInteract(PlayerInteractEntityEvent e){ if(e.getRightClicked().getPersistentDataContainer().has(manager.petKey(),PersistentDataType.STRING))e.setCancelled(true); }
}
