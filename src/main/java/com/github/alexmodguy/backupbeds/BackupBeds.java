package com.github.alexmodguy.backupbeds;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import net.neoforged.fml.ModContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.bus.api.IEventBus;

@Mod("backupbeds")
@EventBusSubscriber(modid = "backupbeds")
public class BackupBeds {
    public static GameRule<Integer> SPAWNPOINT_MAX_COUNT;
    public static GameRule<Integer> DEATH_PUNISHMENT_LEVEL;
    public static ConsumeEffect.Type<RestoresDeathPunishment> RESTORES_DEATH_PUNISHMENT;
    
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
            BackupBeds.DEATH_PUNISHMENT_SPEED = GameRules.registerInteger(
                Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "death_punishment_level"
                ).toString(),
                GameRuleCategory.PLAYER,
                2,0,19
            );
        } else if (event.getRegistry().equals(BuiltInRegistries.CONSUME_EFFECT_TYPE)) {
            RESTORES_DEATH_PUNISHMENT = ConsumeEffect.Type.register(
                ResourceLocation.fromNamespaceAndPath("backupbeds", "restores_death_punishment"),
                new ConsumeEffect.Type<>(
                    RestoresDeathPunishment.CODEC,
                    RestoresDeathPunishment.STREAM_CODEC
                )
            );
        }
    }
    
    public BackupBeds(IEventBus modBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.register(new MediumCoreEvents());
    }
}
