package com.github.alexmodguy.backupbeds;

import com.ibm.icu.text.RuleBasedNumberFormat;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;

@Mod("backupbeds")
public class BackupBeds {
    public static GameRule<Integer> SPAWNPOINT_MAX_COUNT;

    public BackupBeds(ModContainer modContainer) {
        this.SPAWNPOINT_MAX_COUNT = GameRules.registerBoolean(
                Identifier.fromNamespaceAndPath(
                        "minecraft",
                        "spawnpoint_max_count"
                ).toString(),
                GameRuleCategory.PLAYER,
                3,1,128
        );
    }
}
