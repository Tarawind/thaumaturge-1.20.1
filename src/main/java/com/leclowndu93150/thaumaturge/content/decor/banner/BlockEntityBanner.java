package com.leclowndu93150.thaumaturge.content.decor.banner;
import net.minecraft.world.phys.AABB;
import com.leclowndu93150.thaumaturge.port.PortUtil;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.blockentity.AbstractSyncedBlockEntity;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import com.leclowndu93150.thaumaturge.port.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BlockEntityBanner extends AbstractSyncedBlockEntity {
    private @Nullable ResourceKey<IAspect> aspect;

    public BlockEntityBanner(BlockPos pos, BlockState state) {
        super(TTBlockEntities.BANNER.get(), pos, state);
    }

    public @Nullable ResourceKey<IAspect> aspect() {
        return aspect;
    }

    public void setAspect(@Nullable ResourceKey<IAspect> aspect) {
        this.aspect = aspect;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void load(CompoundTag input) {
        HolderLookup.Provider registries = PortUtil.registries();
        super.load(input);
        String id = input.getString("aspect");
        ResourceLocation parsed = id.isEmpty() ? null : ResourceLocation.tryParse(id);
        this.aspect = parsed == null ? null : ResourceKey.create(IAspect.REGISTRY_KEY, parsed);
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        HolderLookup.Provider registries = PortUtil.registries();
        super.saveAdditional(output);
        output.putString("aspect", aspect == null ? "" : aspect.location().toString());
    }

    @Override
    public AABB getRenderBoundingBox() {
        boolean onWall = getBlockState().getBlock() instanceof BannerWallBlock;
        return new AABB(getBlockPos())
                .expandTowards(0, onWall ? -1 : 1, 0)
                .inflate(0.25);
    }
}
