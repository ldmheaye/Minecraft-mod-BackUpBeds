package com.github.alexmodguy.mediumcore.event;
import net.minecraft.world.entity.player.Player;

public class MediumCoreEvents {
    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Player player && !event.getLevel().isClientSide) {
            if (player instanceof ServerPlayer) {
                updateHealth(player, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL));
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide) {
            final Integer deathPunishmentLevel = this.server.getWorldData().getGameRules().get(BackupBeds.DEATH_PUNISHMENT_SPEED);
            player.setData(BackupBeds.DEATH_PUNISHMENT_LEVEL, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL) + deathPunishmentLevel);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        if (!event.isEndConquered() && !player.level().isClientSide) {
            updateHealth(player, player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL));
        }
    }

    private static void updateHealth(Player player, int healthModifiedBy) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        attribute.removePermanentModifier(INITIAL_HEALTH_MODIFIER_UUID);
        attribute.addPermanentModifier(new AttributeModifier(INITIAL_HEALTH_MODIFIER_UUID, "MediumcoreInitialHealthMod", Mediumcore.CONFIG.startingPlayerHealth.get() - 20F, AttributeModifier.Operation.ADDITION));
        attribute.removePermanentModifier(HEALTH_MODIFIER_UUID);
        attribute.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_UUID, "MediumcoreHealthMod", healthModifiedBy, AttributeModifier.Operation.ADDITION));
        player.setHealth(Mth.clamp(player.getHealth(), 0, player.getMaxHealth()));
    }
}
