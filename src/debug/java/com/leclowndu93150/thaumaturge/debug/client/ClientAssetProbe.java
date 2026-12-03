package com.leclowndu93150.thaumaturge.debug.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reports what the client can actually draw, not what the resource files claim: every registered item and every block
 * state is baked through the real model manager and flagged when it falls back to the missing model, resolves a
 * missing sprite, or produces no quads at all. Those three cases are exactly what an empty square in the creative
 * menu, an invisible block in the world, or a half-drawn model look like on screen.
 */
public final class ClientAssetProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-asset-probe");
    private static final int NAME_LIMIT = 80;

    private static boolean done;

    private ClientAssetProbe() {}

    /** @return the number of problems found */
    public static int runOnce(Minecraft minecraft) {
        if (done || minecraft.level == null) {
            return 0;
        }
        done = true;
        BakedModel missingModel = minecraft.getModelManager().getMissingModel();
        TextureAtlasSprite missingSprite = missingModel.getParticleIcon();
        RandomSource random = RandomSource.create(42L);

        List<String> noModel = new ArrayList<>();
        List<String> noSprite = new ArrayList<>();
        List<String> noQuads = new ArrayList<>();

        for (Item item : ForgeRegistries.ITEMS) {
            if (!ForgeRegistries.ITEMS.getKey(item).getNamespace().equals("thaumaturge")) {
                continue;
            }
            String id = ForgeRegistries.ITEMS.getKey(item).getPath();
            ItemStack stack = new ItemStack(item);
            BakedModel model;
            try {
                model = minecraft.getItemRenderer().getModel(stack, minecraft.level, minecraft.player, 0);
            } catch (RuntimeException error) {
                noModel.add(id + "(throw)");
                continue;
            }
            if (model == missingModel) {
                noModel.add(id);
                continue;
            }
            if (model.getParticleIcon() == missingSprite) {
                noSprite.add(id);
            }
            int quads = 0;
            for (BakedQuad quad : model.getQuads(null, null, random)) {
                quads++;
            }
            for (Direction side : Direction.values()) {
                for (BakedQuad quad : model.getQuads(null, side, random)) {
                    quads++;
                }
            }
            if (quads == 0) {
                noQuads.add(id);
            }
        }

        BlockRenderDispatcher dispatcher = minecraft.getBlockRenderer();
        for (Block block : ForgeRegistries.BLOCKS) {
            if (!ForgeRegistries.BLOCKS.getKey(block).getNamespace().equals("thaumaturge")) {
                continue;
            }
            String id = ForgeRegistries.BLOCKS.getKey(block).getPath();
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                BakedModel model;
                try {
                    model = dispatcher.getBlockModel(state);
                } catch (RuntimeException error) {
                    noModel.add("block/" + id + "(throw)");
                    break;
                }
                if (model == missingModel) {
                    noModel.add("block/" + id);
                    break;
                }
                if (model.getParticleIcon() == missingSprite) {
                    noSprite.add("block/" + id);
                }
                int quads = 0;
                for (Direction side : Direction.values()) {
                    for (BakedQuad quad : model.getQuads(state, side, random)) {
                        quads++;
                    }
                }
                for (BakedQuad quad : model.getQuads(state, null, random)) {
                    quads++;
                }
                if (quads == 0) {
                    noQuads.add("block/" + id);
                    break;
                }
            }
        }

        report("no model", noModel);
        report("missing sprite", noSprite);
        report("no quads", noQuads);
        int total = noModel.size() + noSprite.size() + noQuads.size();
        LOGGER.info(
                "uitour assets: noModel={} noSprite={} noQuads={} problems={}",
                noModel.size(),
                noSprite.size(),
                noQuads.size(),
                total);
        return total;
    }

    private static void report(String kind, List<String> names) {
        if (names.isEmpty()) {
            return;
        }
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < Math.min(names.size(), NAME_LIMIT); i++) {
            if (i > 0) {
                line.append(',');
            }
            line.append(names.get(i));
        }
        LOGGER.warn("uitour assets {} ({}): {}", kind, names.size(), line);
    }
}
