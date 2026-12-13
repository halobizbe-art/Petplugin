package vn.petsystem;

import java.util.UUID;
import org.bukkit.entity.EntityType;

public final class PetRecord {
    public final UUID id;
    public final UUID owner;
    public final EntityType type;
    public String name;
    public int level;
    public int exp;
    public int scaleUpgrade;
    public boolean baby;

    public PetRecord(UUID id, UUID owner, EntityType type, String name, int level, int exp, int scaleUpgrade, boolean baby) {
        this.id=id; this.owner=owner; this.type=type; this.name=name; this.level=level; this.exp=exp; this.scaleUpgrade=scaleUpgrade; this.baby=baby;
    }
}
