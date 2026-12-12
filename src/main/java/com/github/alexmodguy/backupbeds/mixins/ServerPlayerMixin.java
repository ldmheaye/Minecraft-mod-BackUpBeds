package com.github.alexmodguy.backupbeds.mixins;

import com.github.alexmodguy.backupbeds.BackupBeds;
import com.github.alexmodguy.backupbeds.misc.ServerPlayerAccessor;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.Optional;
import java.util.Stack;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements ServerPlayerAccessor {
    @Shadow public abstract void sendSystemMessage(Component component);
	@Shadow private RespawnConfig respawnConfig;
	@Shadow private MinecraftServer server;
	
    private Stack<RespawnConfig> beds = new Stack<>();

    public ServerPlayerMixin(final MinecraftServer server, final ServerLevel level, final GameProfile gameProfile, final ClientInformation clientInformation) {
        super(server, level, gameProfile, clientInformation);
    }

    private void saveBedsToTag(ValueOutput output){
    	if (this.beds.isEmpty()) {
    		return;
    	}

        TypedOutputList<RespawnConfig> listTags = output.list("BackupBeds", RespawnConfig.CODEC);
        Iterator<RespawnConfig> iterator = beds.iterator();
        while (iterator.hasNext()) {
            RespawnConfig pos = iterator.next();
            listTags.add(pos);
        }
    }

    private void readBedsFromTag(ValueInput input){
        beds.clear();
        TypedInputList<RespawnConfig> children = input.listOrEmpty("BackupBeds", RespawnConfig.CODEC);
        for(RespawnConfig child : children){
            beds.push(child);
        }
    }

    @Override
    public Stack<RespawnConfig> getBackupBeds(){
        return beds;
    }

    private int getBedIndexInStack(RespawnConfig respawnConfig) {
        for(int i = beds.size() - 1; i >= 0; i--){
            RespawnConfig respawnCfg = beds.get(i);
            if(respawnCfg.sSamePosition(respawnConfig)){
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
        if (respawnConfig != null) {
            int i = getBedIndexInStack(respawnConfig);
            if (beds.size() < BackupBeds.CONFIG.backupBedTrackCount.get() && i == -1) {
                beds.push(respawnConfig);
                this.respawnConfig = respawnConfig;
                switch (beds.size()) {
                    case 0:
                    	this.sendSystemMessage(this.SPAWN_SET_MESSAGE);
						break;//保留死代码
                    case 1:
						this.sendSystemMessage(Component.translatable("message.backupbeds.respawn_set_1"));
						break;
                    case 2:
						this.sendSystemMessage(Component.translatable("message.backupbeds.respawn_set_2"));
						break;
                    case 3:
						this.sendSystemMessage(Component.translatable("message.backupbeds.respawn_set_3"));
						break;
                    default:
						this.sendSystemMessage(Component.translatable("message.backupbeds.respawn_set_n", beds.size()));
                }
            }else if(beds.size() >= BackupBeds.CONFIG.backupBedTrackCount.get() && i == -1){
                beds.remove(0);
                beds.push(respawnConfig);
                this.respawnConfig = respawnConfig;
                this.sendSystemMessage(Component.translatable("message.backupbeds.respawn_points_exceeded"));
                this.sendSystemMessage(Component.translatable("message.backupbeds.removing_the_oldest_bed"));
            }else{
            	beds.remove(i);
            	beds.push(respawnConfig);
                switch (box.size()) {
                    case 0:
                    	this.sendSystemMessage(this.SPAWN_SET_MESSAGE);
						break;//保留死代码
                    case 1:
						this.sendSystemMessage(Component.translatable("message.backupbeds.can_already_respawn_at_1"));
						break;
                    case 2:
						this.sendSystemMessage(Component.translatable("message.backupbeds.can_already_respawn_at_2"));
						break;
                    case 3:
						this.sendSystemMessage(Component.translatable("message.backupbeds.can_already_respawn_at_3"));
						break;
                    default:
						this.sendSystemMessage(Component.translatable("message.backupbeds.can_already_respawn_at_n", i));
                }
            }
            ci.cancel();
        }
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;getRespawnConfig()Lnet/minecraft/server/level/ServerPlayer/RespawnConfig;",
            cancellable = true,
            at = @At(
                    value = "HEAD"
            ))
    private void backupbeds_getRespawnConfig(CallbackInfoReturnable<RespawnConfig> cir) {
    	for (int i = beds.size()-1 ;i >= 0; i--) {
    		RespawnConfig config = beds.get(i);
    		ServerLevel respawnLevel = this.server.getLevel(RespawnConfig.getDimensionOrDefault(config));
    		if (respawnLevel != null && config != null) {
				Optional<ServerPlayer.RespawnPosAngle> respawn = ServerPlayer.findRespawnAndUseSpawnBlock(respawnLevel, respawnConfig, false);
				if (respawn.isPresent()) {
					this.respawnConfig = config;
					return;
				} else {
					beds.pop();
				}
			} else {
				beds.pop();
			}
    	}
    	this.respawnConfig = null;
    }

    @Inject(method = "Lnet/minecraft/server/level/ServerPlayer;copyRespawnPosition(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At(
                    value = "TAIL"
            ))
    private void backupbeds_copyRespawnPosition(final ServerPlayer player) {
        this.beds.clear();
        this.beds.addAll(((ServerPlayerAccessor)serverPlayer).getBackupBeds());
    }
}
