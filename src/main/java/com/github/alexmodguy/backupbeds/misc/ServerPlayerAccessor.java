package com.github.alexmodguy.backupbeds.misc;

import net.minecraft.server.level.ServerPlayer.RespawnConfig;

import java.util.Stack;

public interface ServerPlayerAccessor {

    Stack<RespawnConfig> getBackupBeds();
}
