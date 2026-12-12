package com.github.alexmodguy.backupbeds;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.gamerules.GameRule;

@Mod("backupbeds")
public class BackupBeds {
    public static GameRule<Integer> SPAWNPOINT_MAX_COUNT;

    public BackupBeds(ModContainer modContainer) {
        this.SPAWNPOINT_MAX_COUNT = GameRules.registerInteger(
                Identifier.fromNamespaceAndPath(
                        "minecraft",
                        "spawnpoint_max_count"
                ).toString(),
                GameRuleCategory.PLAYER,
                3,1,128
        );
    }
}
