package com.leclowndu93150.thaumaturge.content.taint.ecology;

import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;

import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

final class TaintLegacyData {
    private TaintLegacyData() {}

    static void importChunk(ServerLevel level, LevelChunk chunk) {
        if (PortAttachments.get(chunk, TTAttachments.TAINT_LEGACY_IMPORTED.get())) return;
        TaintEcologyState.get(level).copyTo(chunk);
        TaintBiomeState.get(level).copyTo(chunk);
        PortAttachments.set(chunk, TTAttachments.TAINT_LEGACY_IMPORTED.get(), true);
        chunk.setUnsaved(true);
    }
}
