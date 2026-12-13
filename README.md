# PetSystem 1.0.0

Plugin source project for Paper 1.21.11 / Java 21. Pets are normal Minecraft mobs, so Java and Bedrock players can see them through Geyser without a custom model/resource pack.

## Build

Requires JDK 21 and Maven 3.9+ (network access to PaperMC Maven repository).

```bash
mvn clean package
```

The output JAR will be `target/PetSystem-1.0.0.jar`.

## Install

1. Build the JAR using the command above.
2. Put `PetSystem-1.0.0.jar` in `plugins/`.
3. Restart Paper 1.21.11.
4. Edit `plugins/PetSystem/config.yml` as needed.

## Commands

- `/pet` - open pet collection; click a pet to summon it.
- `/pet capture` - admin-only: receive the capture lead.
- `/pet recall` - recall your active pet.
- `/pet rename <UUID> <name>` - rename a pet. UUID is shown in the collection GUI lore.
- `/pet upgrade <UUID>` - increase that pet's Scale upgrade level.
- `/pet summon <UUID>` - summon a specific pet.

## Collection

An admin gets the special lead with `/pet capture`, then right-clicks an animal with it. The animal is stored and removed from the world. The player can then open `/pet` and click the pet to summon it.

## Entity identity and names

The player's custom name is stored separately from the original Bukkit `EntityType`. Scale configuration is looked up using the original EntityType (for example `WOLF`), never the custom name. Renaming a pet cannot change its growth rules.

## Growth and compatibility

- Ageable entities are summoned as baby entities by default (`baby-by-default: true`).
- Scale is applied only to EntityTypes listed in `scale-entities`, and only if the spawned entity actually exposes the Scale attribute. Unsupported attributes are safely skipped.
- The Scale attribute is a server-side entity attribute; Geyser translates the resulting mob appearance for Bedrock clients. Exact visual scale support may vary by mob and Bedrock client version.
- Pets are invulnerable, cannot be picked up/interacted with, follow their owner, and are recalled on logout.
- Pet data is stored in `plugins/PetSystem/pets.yml`.

## Important first-version limitations

This is a starter implementation, not a fully production-hardened release. Upgrade currently increments Scale only; economy charging, richer GUI navigation, permissions per command, ownership transfer, pet combat skills, and automatic respawn on login are not implemented. The config's `max-active-pets` is reserved; the current implementation allows one active pet per player.
