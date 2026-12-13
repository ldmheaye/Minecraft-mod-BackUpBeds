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
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.common.NeoForge;

import com.github.alexmodguy.mediumcore.event.MediumCoreEvents;

import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;

@Mod("backupbeds")
@EventBusSubscriber(modid = "backupbeds")
public class BackupBeds {
    public static GameRule<Integer> SPAWNPOINT_MAX_COUNT;
    public static GameRule<Integer> DEATH_PUNISHMENT_SPEED;
    public static ConsumeEffect.Type<RestoresDeathPunishment> RESTORES_DEATH_PUNISHMENT;
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "backupbeds");
    public static final Supplier<AttachmentType<Integer>> DEATH_PUNISHMENT_LEVEL = ATTACHMENT_TYPES.register(
        "death_punishment_level", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("DeathPunishmentLevel")).copyOnDeath().build()
    );
    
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
                    "death_punishment_speed"
                ).toString(),
                GameRuleCategory.PLAYER,
                2,0,19
            );
        } else if (event.getRegistry().equals(BuiltInRegistries.CONSUME_EFFECT_TYPE)) {
            RESTORES_DEATH_PUNISHMENT = (ConsumeEffect.Type<RestoresDeathPunishment>) Registry.register(
                BuiltInRegistries.CONSUME_EFFECT_TYPE, 
                Identifier.fromNamespaceAndPath("backupbeds", "restores_death_punishment"), 
                new ConsumeEffect.Type<RestoresDeathPunishment>(RestoresDeathPunishment.CODEC, RestoresDeathPunishment.STREAM_CODEC)
            );
            // RESTORES_DEATH_PUNISHMENT = ConsumeEffect.Type.register(//register为私有方法
            //     Identifier.fromNamespaceAndPath("backupbeds", "restores_death_punishment").toString(),
            //     RestoresDeathPunishment.CODEC,
            //     RestoresDeathPunishment.STREAM_CODEC
            // );
        }
    }
    
    public BackupBeds(IEventBus modBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(new MediumCoreEvents());
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
