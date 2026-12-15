package com.github.alexmodguy.mediumcore.event;
import com.github.alexmodguy.backupbeds.BackupBeds;

import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class MediumCoreEvents {
    private static final Identifier DEATH_PUNISHMENT_MODIFIER_ID = Identifier.fromNamespaceAndPath("backupbeds", "death_punishment_modifier");
    
    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Player player && !event.getLevel().isClientSide()) {
            if (player instanceof ServerPlayer) {
                updateHealth(player, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL));
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        if (event.getEntity() instanceof Player player) {
            Level level = player.level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                final Integer deathPunishmentLevel = serverLevel.getGameRules().get(BackupBeds.DEATH_PUNISHMENT_SPEED);
                player.setData(BackupBeds.DEATH_PUNISHMENT_LEVEL, Math.clamp(player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL) + deathPunishmentLevel,0,65535));
            }
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        if (!event.isEndConquered() && !player.level().isClientSide()) {
            updateHealth(player, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL));
        }
    }

    private static final Identifier MAX_HUNGER_ID = Identifier.fromNamespaceAndPath("food_api", "max_hunger");
    public static void updateHealth(Player player, int healthModifiedBy) {
        healthModifiedBy = Math.clamp(healthModifiedBy,0,19);
        AttributeInstance attribute1 = player.getAttribute(Attributes.MAX_HEALTH);
        // 依赖模组https://github.com/AxosotleLabs/food-api
        AttributeInstance attribute2 = player.getAttribute(BuiltInRegistries.ATTRIBUTE.get(MAX_HUNGER_ID).orElse(null));
        attribute1.removeModifier(DEATH_PUNISHMENT_MODIFIER_ID);
        attribute1.addPermanentModifier(new AttributeModifier(
            DEATH_PUNISHMENT_MODIFIER_ID,
            -healthModifiedBy,
            AttributeModifier.Operation.ADD_VALUE
        ));
        attribute2.removeModifier(DEATH_PUNISHMENT_MODIFIER_ID);
        attribute2.addPermanentModifier(new AttributeModifier(
            DEATH_PUNISHMENT_MODIFIER_ID,
            -healthModifiedBy,
            AttributeModifier.Operation.ADD_VALUE
        ));
        player.setHealth(Math.clamp(player.getHealth(), 0, player.getMaxHealth()));
        
        player.getFoodData().setFoodLevel(Math.clamp(player.getFoodData().getFoodLevel(), 0, 20-healthModifiedBy));
        player.getFoodData().setSaturation(Math.clamp(player.getFoodData().getSaturationLevel(), 0, 20-healthModifiedBy));
    }
}
