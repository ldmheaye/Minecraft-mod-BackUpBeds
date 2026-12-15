package com.github.alexmodguy.backupbeds;

import net.minecraft.world.item.consume_effects.ConsumeEffect;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import com.github.alexmodguy.mediumcore.event.MediumCoreEvents;

public record RestoresDeathPunishment(int amount) implements ConsumeEffect {
    public static final MapCodec<RestoresDeathPunishment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("amount").forGetter(RestoresDeathPunishment::amount)
        ).apply(instance, RestoresDeathPunishment::new)
    );

    public static final StreamCodec STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.INT, RestoresDeathPunishment::amount,
            RestoresDeathPunishment::new
        );

    @Override
    public ConsumeEffect.Type getType() {
        return BackupBeds.RESTORES_DEATH_PUNISHMENT;
    }

    @Override
    public boolean apply(Level level, ItemStack stack, LivingEntity user) {
        if (level.isClientSide()) return false;
        if (user instanceof Player player && level instanceof ServerLevel serverLevel) {
            int amounte = amount;
            if (amounte == 0) {
                amounte = serverLevel.getGameRules().get(BackupBeds.DEATH_PUNISHMENT_SPEED);
            }
            int dataAmount = Math.max(player.getData(BackupBeds.DEATH_PUNISHMENT_LEVEL) - Math.clamp(amounte,-32768,32767), 0);
            player.setData(BackupBeds.DEATH_PUNISHMENT_LEVEL,Math.min(65535,dataAmount));
            MediumCoreEvents.updateHealth(player,dataAmount);
        }
        return true;
    }
}
