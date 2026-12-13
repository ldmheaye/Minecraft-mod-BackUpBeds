package com.github.alexmodguy.backupbeds.mixins;

import com.github.alexmodguy.backupbeds.BackupBeds;
import com.github.alexmodguy.backupbeds.misc.ServerPlayerAccessor;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Optional;
import java.util.ArrayDeque;
import java.util.Deque;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements ServerPlayerAccessor {
    @Shadow public abstract void sendSystemMessage(Component component);
	@Shadow private RespawnConfig respawnConfig;
	@Shadow private static Component SPAWN_SET_MESSAGE;
	@Shadow private MinecraftServer server;
	
	@Shadow
    private static Optional<ServerPlayer.RespawnPosAngle> findRespawnAndUseSpawnBlock(
        ServerLevel level, RespawnConfig respawnConfig, boolean abcdefg
    ) {
        return Optional.empty(); 
    }
    
    private ArrayDeque<RespawnConfig> beds = new ArrayDeque<>();

    public ServerPlayerMixin(final Level level, final GameProfile gameProfile) {
        super(level, gameProfile);
    }

    private void saveBedsToTag(ValueOutput output){
    	if (this.beds.isEmpty()) {
    		return;
    	}

        ValueOutput.TypedOutputList<RespawnConfig> listTags = output.list("BackupBeds", RespawnConfig.CODEC);
        Iterator<RespawnConfig> iterator = beds.iterator();
        while (iterator.hasNext()) {
            RespawnConfig pos = iterator.next();
            listTags.add(pos);
        }
    }

    private void readBedsFromTag(ValueInput input){
        beds.clear();
        ValueInput.TypedInputList<RespawnConfig> children = input.listOrEmpty("BackupBeds", RespawnConfig.CODEC);
        for(RespawnConfig child : children){
            beds.addLast(child);
        }
    }

    @Override
    public ArrayDeque<RespawnConfig> getBackupBeds(){
        return beds;
    }

    private int getBedIndexInStack(RespawnConfig respawnConfig) {
        for(int i = beds.size() - 1; i >= 0; i--){
            RespawnConfig respawnCfg = beds.get(i);
            if(respawnCfg.isSamePosition(respawnConfig)){
                return i;
            }
        }
        return -1;
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V",
            cancellable = true,
            at = @At(
                    value = "TAIL"
            ))
    private void backupbeds_readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        readBedsFromTag(input);
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V",
            cancellable = true,
            at = @At(
                    value = "TAIL"
            ))
    private void backupbeds_addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
        saveBedsToTag(output);
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V",
            at = @At(
                    value = "TAIL"
            ))
    private void backupbeds_restoreFrom(ServerPlayer serverPlayer, boolean idk, CallbackInfo ci) {
        this.beds.clear();
        this.beds.addAll(((ServerPlayerAccessor)serverPlayer).getBackupBeds());
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V",
            cancellable = true,
            at = @At(
                    value = "HEAD"
            ))
    private void backupbeds_setRespawnPosition(final RespawnConfig respawnConfig, final boolean showMessage, CallbackInfo ci) {
		final Integer backupBedTrackCount = this.server.getWorldData().getGameRules().get(BackupBeds.SPAWNPOINT_MAX_COUNT);
        if (respawnConfig != null) {
            ci.cancel();
            int i = getBedIndexInStack(respawnConfig);
            if (beds.size() < backupBedTrackCount || i != -1) {
            	if (i != -1) {
            		beds.remove(i);
            	}
                beds.push(respawnConfig);
                this.respawnConfig = respawnConfig;
                if(!showMessage) {
                	return;
                }
				if (backupBedTrackCount < 2) {
					this.sendSystemMessage(SPAWN_SET_MESSAGE);
					return;
				}
				if (i == (beds.size()-1)) {
					return;
				}
                switch (beds.size()) {
                    case 1:
						this.sendSystemMessage(Component.translatable("block.backupbeds.set_spawn_1"));
						break;
                    case 2:
						this.sendSystemMessage(Component.translatable("block.backupbeds.set_spawn_2"));
						break;
                    case 3:
						this.sendSystemMessage(Component.translatable("block.backupbeds.set_spawn_3"));
						break;
                    default:
						this.sendSystemMessage(Component.translatable("block.backupbeds.set_spawn_n", beds.size()));
                }
            }else{
                beds.remove(0);
                beds.push(respawnConfig);
                this.respawnConfig = respawnConfig;
                if(!showMessage) {
                	return;
                }
				if (backupBedTrackCount < 2) {
					this.sendSystemMessage(SPAWN_SET_MESSAGE);
					return;
				}
                this.sendSystemMessage(Component.translatable("block.backupbeds.respawn_points_exceeded"));
                this.sendSystemMessage(Component.translatable("block.backupbeds.removing_the_oldest_bed"));
            }
        }
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;getRespawnConfig()Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;",
            cancellable = true,
            at = @At(
                    value = "HEAD"
            ))
    private void backupbeds_getRespawnConfig(CallbackInfoReturnable<RespawnConfig> cir) {
		this.respawnConfig = null;
		final Integer backupBedTrackCount = this.server.getWorldData().getGameRules().get(BackupBeds.SPAWNPOINT_MAX_COUNT);
    	while (beds.size() > backupBedTrackCount) {
    	    beds.removeLast();
    	}
    	for (int i = beds.size()-1 ;i >= 0; i--) {
    		RespawnConfig config = beds.get(i);
    		ServerLevel respawnLevel = this.server.getLevel(RespawnConfig.getDimensionOrDefault(config));
    		if (respawnLevel != null && config != null) {
				Optional<ServerPlayer.RespawnPosAngle> respawn = findRespawnAndUseSpawnBlock(respawnLevel, config, false);
				if (respawn.isPresent()) {
					if (this.respawnConfig == null) {
						this.respawnConfig = config;
					}
					return;
				} else {
					beds.remove(i);
				}
			} else {
				beds.remove(i);
			}
    	}
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;copyRespawnPosition(Lnet/minecraft/server/level/ServerPlayer;)V",
            cancellable = true,
			at = @At(
                    value = "TAIL"
            ))
    private void backupbeds_copyRespawnPosition(final ServerPlayer player, CallbackInfo ci) {
        this.beds.clear();
        this.beds.addAll(((ServerPlayerAccessor)player).getBackupBeds());
    }
}
