package com.leclowndu93150.thaumaturge.content.taint.flux;

import com.leclowndu93150.thaumaturge.client.taint.FluxGooClientExtensions;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fluids.FluidType;

public final class FluxGooFluidType extends FluidType {
    private static final double DRAG = 0.0001D;

    public FluxGooFluidType(Properties properties) {
        super(properties);
    }

    @Override
    public double motionScale(Entity entity) {
        return DRAG;
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        if (FMLEnvironment.dist.isClient()) {
            consumer.accept(new FluxGooClientExtensions());
        }
    }
}
