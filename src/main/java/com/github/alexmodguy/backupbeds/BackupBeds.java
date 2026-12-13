package com.github.alexmodguy.backupbeds;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.core.registries.BuiltInRegistries;

import net.neoforged.fml.ModContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod("backupbeds")
@EventBusSubscriber(modid = "backupbeds")
public class BackupBeds {
    public static GameRule<Integer> SPAWNPOINT_MAX_COUNT;
    public static GameRule<Integer> DEATH_PUNISHMENT_LEVEL;
    
    @SubscribeEvent
    static void registerSetup(RegisterEvent event) {
        if (event.getRegistry().equals(BuiltInRegistries.GAME_RULE)) {
            BackupBeds.SPAWNPOINT_MAX_COUNT = GameRules.registerInteger(
                Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "spawnpoint_max_count"
                ).toString(),
                GameRuleCategory.PLAYER,
                3,1,128
            );
        }
        if (event.getRegistry().equals(BuiltInRegistries.GAME_RULE)) {
            BackupBeds.DEATH_PUNISHMENT_SPEED = GameRules.registerInteger(
                Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "death_punishment_level"
                ).toString(),
                GameRuleCategory.PLAYER,
                2,0,19
            );
        }
    }
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "backupbeds");
    public static final Supplier<AttachmentType<Integer>> DEATH_PUNISHMENT_LEVEL = ATTACHMENT_TYPES.register(
        "DeathPunishmentLevel", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("DeathPunishmentLevel")).copyOnDeath().build()
    );
    public BackupBeds(IEventBus modBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
    }
}
