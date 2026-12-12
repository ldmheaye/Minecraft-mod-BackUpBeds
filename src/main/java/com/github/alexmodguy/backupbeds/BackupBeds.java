package com.github.alexmodguy.backupbeds;

import com.ibm.icu.text.RuleBasedNumberFormat;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;

@Mod("backupbeds")
public class BackupBeds {
    public static final Logger LOGGER = LogManager.getLogger("backupbeds");
    public static final ModConfigSpec CONFIG_SPEC;
    public static final BackupBedsConfig CONFIG;

    static {
        {
            final Pair<BackupBedsConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(BackupBedsConfig::new);
            CONFIG = specPair.getLeft();
            CONFIG_SPEC = specPair.getRight();
        }
    }

    public BackupBeds(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, CONFIG_SPEC);
    }
}
