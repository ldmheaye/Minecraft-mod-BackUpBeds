package com.github.alexmodguy.backupbeds;

import net.neoforged.neoforge.common.ModConfigSpec;

public class BackupBedsConfig {

    public final ModConfigSpec.IntValue backupBedTrackCount;

    public BackupBedsConfig(final ModConfigSpec.Builder builder) {
        backupBedTrackCount = builder.comment("The maximum amount of backup beds tracked by the server for each player.").translation("backup_bed_track_count").defineInRange("backup_bed_track_count", 3, 0, 100);
    }
}
