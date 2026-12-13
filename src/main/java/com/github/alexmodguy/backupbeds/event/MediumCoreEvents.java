package com.github.alexmodguy.mediumcore.event;
import net.minecraft.world.entity.player.Player;

import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.resources.Identifier;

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
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            final Integer deathPunishmentLevel = this.server.getWorldData().getGameRules().get(BackupBeds.DEATH_PUNISHMENT_SPEED);
            player.setData(BackupBeds.DEATH_PUNISHMENT_LEVEL, Mth.clamp(player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL) + deathPunishmentLevel,0,19));
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        if (!event.isEndConquered() && !player.level().isClientSide()) {
            updateHealth(player, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL));
        }
    }

    private static void updateHealth(Player player, int healthModifiedBy) {
        AttributeInstance attribute1 = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance attribute2 = player.getAttribute(AttributeRegistries.MAX_HUNGER);//依赖模组https://github.com/AxosotleLabs/food-api
        attribute1.removePermanentModifier(DEATH_PUNISHMENT_MODIFIER_ID);
        attribute1.addPermanentModifier(new AttributeModifier(
            DEATH_PUNISHMENT_MODIFIER_ID,
            -healthModifiedBy,
            AttributeModifier.Operation.ADD_VALUE
        ));
        attribute2.removePermanentModifier(DEATH_PUNISHMENT_MODIFIER_ID);
        attribute2.addPermanentModifier(new AttributeModifier(
            DEATH_PUNISHMENT_MODIFIER_ID,
            -healthModifiedBy,
            AttributeModifier.Operation.ADD_VALUE
        ));
        player.setHealth(Mth.clamp(player.getHealth(), 0, player.getMaxHealth()));
        
        player.getFoodData().setFoodLevel(Math.clamp(player.getFoodData().getFoodLevel(), 0, 20-healthModifiedBy));
        player.getFoodData().setSaturation(Math.clamp(player.getFoodData().getSaturation(), 0, 20-healthModifiedBy));
    }
}
