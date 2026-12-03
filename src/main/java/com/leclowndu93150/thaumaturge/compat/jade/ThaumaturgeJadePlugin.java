package com.leclowndu93150.thaumaturge.compat.jade;

import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.leclowndu93150.thaumaturge.content.eldritch.block.BlockEntityEldritchObelisk;
import com.leclowndu93150.thaumaturge.content.essentia.advancedfurnace.BlockEntityAdvancedAlchemicalFurnace;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.BlockEntityInfernalFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration. Every provider lives on the server side of the connection (the data is encoded into the plugin
 * channel), except the two tooltip components and the icon override.
 */
@WailaPlugin
public final class ThaumaturgeJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(BlockDetailsDataProvider.INSTANCE, BlockEntity.class);
        registration.registerEntityDataProvider(GolemDataProvider.INSTANCE, EntityThaumaturgeGolem.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        JadeConfig.register(registration);
        JadeMachineIconProvider.register(registration);
        registration.addRayTraceCallback((hit, accessor, original) -> {
            if (accessor instanceof BlockAccessor blockAccessor) {
                BlockEntity controller = JadeBlockProviderHolder.resolve(blockAccessor);
                boolean fullPreview = controller instanceof BlockEntityGolemBuilder
                        || controller instanceof BlockEntityThaumatorium
                        || controller instanceof BlockEntityInfernalFurnace
                        || controller instanceof BlockEntityEldritchObelisk;
                if (fullPreview
                        || (controller instanceof BlockEntityAdvancedAlchemicalFurnace furnace
                                && furnace.isAssembled())) {
                    BlockAccessor.Builder builder = registration
                            .blockAccessor()
                            .from(blockAccessor)
                            .hit(((BlockHitResult) blockAccessor.getHitResult())
                                    .withPosition(controller.getBlockPos()))
                            .blockState(controller.getBlockState())
                            .blockEntity(controller);
                    if (fullPreview) {
                        builder.fakeBlock(new ItemStack(controller.getBlockState().getBlock()));
                    }
                    return builder.build();
                }
            }
            return accessor;
        });
        registration.registerBlockComponent(NodeComponentProvider.INSTANCE, Block.class);
        registration.registerBlockComponent(BlockDetailsComponentProvider.INSTANCE, Block.class);
        registration.registerEntityComponent(GolemComponentProvider.INSTANCE, EntityThaumaturgeGolem.class);
        Thaumaturge.LOGGER.info(
                "JADE: registered {} block handlers, 31 display options and 3 tooltip components",
                JadeBlockProviderHolder.HANDLERS.size());
    }
}
