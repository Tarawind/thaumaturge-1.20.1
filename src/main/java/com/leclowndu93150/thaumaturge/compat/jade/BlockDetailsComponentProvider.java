package com.leclowndu93150.thaumaturge.compat.jade;

import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.addon.core.ObjectNameProvider;
import snownee.jade.addon.universal.FluidStorageProvider;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.IElementHelper;

public enum BlockDetailsComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final int DEFAULT_PRIORITY = 1100;

    @Override
    public ResourceLocation getUid() {
        return BlockDetailsDataProvider.UID;
    }

    @Override
    public boolean isRequired() {
        return true;
    }

    @Override
    public int getDefaultPriority() {
        return DEFAULT_PRIORITY;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        TTNbt.read(accessor.getServerData(), BlockDetailsDataProvider.DATA, JadeBlockDetails.CODEC)
                .ifPresent(data -> {
                    if (!JadeConfig.shouldShow(config, data.option(), accessor)) {
                        if (data.hideFluid()) {
                            tooltip.remove(FluidStorageProvider.INSTANCE.getUid());
                        }
                        return;
                    }
                    data.title().ifPresent(title -> {
                        tooltip.remove(ObjectNameProvider.INSTANCE.getUid());
                        tooltip.add(0, IElementHelper.get().text(IThemeHelper.get().title(title)));
                    });
                    data.summary().forEach(tooltip::add);
                    if (accessor.showDetails()) {
                        data.details().forEach(tooltip::add);
                    }
                });
    }
}
