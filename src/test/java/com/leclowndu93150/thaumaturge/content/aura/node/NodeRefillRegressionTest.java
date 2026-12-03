package com.leclowndu93150.thaumaturge.content.aura.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.nodes.NodeModifier;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class NodeRefillRegressionTest {
    private static BlockEntityNode node() {
        return new BlockEntityNode(mock(BlockEntityType.class), BlockPos.ZERO, mock(BlockState.class));
    }

    private static void setInt(BlockEntityNode node, String name, int value) throws Exception {
        Field field = BlockEntityNode.class.getDeclaredField(name);
        field.setAccessible(true);
        field.setInt(node, value);
    }

    private static ServerLevel generatedLevel(RandomSource random) {
        ServerLevel level = mock(ServerLevel.class);
        ServerChunkCache chunkSource = mock(ServerChunkCache.class);
        when(level.getChunkSource()).thenReturn(chunkSource);
        when(chunkSource.getChunkNow(anyInt(), anyInt())).thenReturn(mock(LevelChunk.class));
        when(level.getRandom()).thenReturn(random);
        when(level.getBlockState(any(BlockPos.class))).thenReturn(Blocks.AIR.defaultBlockState());
        return level;
    }

    @Test
    void fullyDrainedAspectCanRefillFromAura() throws Exception {
        Method feeding = BlockEntityNode.class.getDeclaredMethod(
                "handleFeeding", ServerLevel.class, BlockPos.class, boolean.class);
        feeding.setAccessible(true);
        RandomSource random = mock(RandomSource.class);
        ServerLevel level = generatedLevel(random);
        Holder<IAspect> aspect = Holder.direct(mock(IAspect.class));
        for (int lock : new int[] {0, 1, 2}) {
            BlockEntityNode node = node();
            node.aspectsBase = AspectList.ofEntries(List.of(new AspectInstance(aspect, 1)));
            node.aspects = node.aspectsBase;
            node.setNodeModifier(NodeModifier.BRIGHT);
            setInt(node, "lock", lock);
            setInt(node, "count", 8000);
            assertTrue(node.drain(aspect, 1));
            try (MockedStatic<AuraHelper> aura = mockStatic(AuraHelper.class)) {
                aura.when(() -> AuraHelper.drainVis(level, BlockPos.ZERO, 3.0F, false))
                        .thenReturn(3.0F);
                feeding.invoke(node, level, BlockPos.ZERO, false);
            }
            assertEquals(1, node.aspects.amountOf(aspect));
        }
    }
}
