package vn.petsystem;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

public final class PetCommand implements CommandExecutor {
    private final PetSystemPlugin plugin; private final PetManager manager;
    public PetCommand(PetSystemPlugin plugin,PetManager manager){this.plugin=plugin;this.manager=manager;}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(!(sender instanceof Player p)){sender.sendMessage("Lenh nay chi danh cho nguoi choi.");return true;}
        if(args.length==0){open(p);return true;}
        switch(args[0].toLowerCase(Locale.ROOT)){
            case "capture", "long" -> { if(!p.hasPermission("petsystem.admin")){p.sendMessage(ChatColor.RED+"Ban khong co quyen.");return true;} p.getInventory().addItem(new PetListener(plugin,manager).captureItem()); p.sendMessage(ChatColor.GREEN+"Da nhan Long Thu Phuc. Chuot phai vao dong vat de thu phuc."); }
            case "rename" -> { if(args.length<3){p.sendMessage(ChatColor.YELLOW+"/pet rename <UUID> <ten>");return true;} try{String name=String.join(" ",Arrays.copyOfRange(args,2,args.length)); if(manager.rename(p,UUID.fromString(args[1]),name))p.sendMessage(ChatColor.GREEN+"Da doi ten PET thanh "+name);else p.sendMessage(ChatColor.RED+"Khong tim thay PET cua ban.");}catch(IllegalArgumentException ex){p.sendMessage(ChatColor.RED+"UUID khong hop le.");} }
            case "upgrade" -> { if(args.length<2){p.sendMessage(ChatColor.YELLOW+"/pet upgrade <UUID>");return true;} try{if(manager.upgrade(p,UUID.fromString(args[1])))p.sendMessage(ChatColor.GREEN+"Da tang Scale cho PET.");else p.sendMessage(ChatColor.RED+"Khong the nang cap PET nay.");}catch(IllegalArgumentException ex){p.sendMessage(ChatColor.RED+"UUID khong hop le.");} }
            case "summon" -> { if(args.length<2){p.sendMessage(ChatColor.YELLOW+"/pet summon <UUID>");return true;} try{PetRecord pet=manager.get(UUID.fromString(args[1]));if(pet!=null&&manager.summon(p,pet))p.sendMessage(ChatColor.GREEN+"Da trieu hoi "+pet.name);else p.sendMessage(ChatColor.RED+"Khong the trieu hoi PET nay.");}catch(IllegalArgumentException ex){p.sendMessage(ChatColor.RED+"UUID khong hop le.");} }
            case "recall" -> {manager.recall(p.getUniqueId());p.sendMessage(ChatColor.GREEN+"Da thu hoi PET.");}
            default -> {p.sendMessage(ChatColor.YELLOW+"/pet | /pet recall | /pet summon <UUID> | /pet rename <UUID> <ten> | /pet upgrade <UUID>");}
        } return true;
    }
    private void open(Player p){
        List<PetRecord> list=new ArrayList<>(manager.owned(p.getUniqueId()));
        Inventory inv=Bukkit.createInventory(null,54,ChatColor.DARK_GREEN+"Bo suu tap PET");
        for(int i=0;i<Math.min(45,list.size());i++){
            PetRecord pet=list.get(i); Material icon=Material.matchMaterial(pet.type.name()); if(icon==null||!icon.isItem())icon=Material.LEAD;
            ItemStack item=new ItemStack(icon); ItemMeta meta=item.getItemMeta(); meta.setDisplayName(ChatColor.GREEN+pet.name);
            meta.setLore(List.of(ChatColor.GRAY+"Loai: "+pet.type.name(),ChatColor.GRAY+"Level: "+pet.level,ChatColor.GRAY+"EXP: "+pet.exp,ChatColor.GRAY+"Scale upgrade: +"+pet.scaleUpgrade,ChatColor.YELLOW+"UUID: "+pet.id,ChatColor.GREEN+"Click de trieu hoi PET."));
            item.setItemMeta(meta); inv.setItem(i,item);
        }
        ItemStack recall=new ItemStack(Material.BARRIER);ItemMeta rm=recall.getItemMeta();rm.setDisplayName(ChatColor.RED+"Thu hoi PET");recall.setItemMeta(rm);inv.setItem(49,recall);
        p.openInventory(inv);
    }
              }
              
