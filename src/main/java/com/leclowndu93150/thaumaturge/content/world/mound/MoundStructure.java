package com.leclowndu93150.thaumaturge.content.world.mound;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.leclowndu93150.thaumaturge.registry.TTStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class MoundStructure extends SinglePieceStructure {
    public static final com.mojang.serialization.MapCodec<MoundStructure> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    instance.group(settingsCodec(instance)).apply(instance, MoundStructure::new));

    public MoundStructure(Structure.StructureSettings settings) {
        super(MoundPiece::new, MoundLayout.SIZE_X, MoundLayout.SIZE_Z, settings);
    }

    @Override
    public StructureType<?> type() {
        return TTStructures.MOUND.get();
    }
}
