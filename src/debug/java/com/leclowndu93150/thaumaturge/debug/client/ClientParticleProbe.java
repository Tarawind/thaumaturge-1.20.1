package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import com.leclowndu93150.thaumaturge.port.mc.core.particles.ColorParticleOption;
import com.leclowndu93150.thaumaturge.registry.TTColorParticleType;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Spawns every registered Thaumaturge particle once in a grid in front of the player and photographs it, so a type
 * that draws nothing can be told apart from one that is merely not spawned by gameplay yet. Two frames are taken: one
 * just after the spawn, which still holds the shortest lived types, and one later, which holds the delayed ones.
 * Run it in daylight, or dark particles vanish into the sky.
 * Enabled with {@code -Dthaumaturge.particleprobe=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientParticleProbe {
    private static final String PROPERTY = "thaumaturge.particleprobe";
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-particle-probe");
    private static final int PER_ROW = 9;
    private static final double SPACING = 1.4D;
    // Far enough that the widest row still fits the horizontal field of view at this spacing.
    private static final double DISTANCE = 9.0D;
    private static final int START_TICK = 80;
    private static final int EARLY_SHOT = 6;
    private static final int LATE_SHOT = 24;

    private static int tick;
    private static boolean staged;
    private static boolean pendingEarly;
    private static boolean pendingLate;
    private static boolean done;
    private static boolean guiHidden;
    private static int restoreTicks;

    private ClientParticleProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!PortUtil.flag(PROPERTY)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (done) {
            // Fallback only: the late grab restores the HUD itself, and restoring before that frame is captured would
            // put the HUD over the grid. This covers a screenshot callback that never runs.
            if (++restoreTicks > 100 && minecraft.options.hideGui != guiHidden) {
                minecraft.options.hideGui = guiHidden;
            }
            return;
        }
        if (!staged) {
            if (++tick < START_TICK) {
                return;
            }
            if (minecraft.screen != null) {
                minecraft.setScreen(null);
            }
            // The vanilla HUD and the join toast would sit on top of the grid.
            minecraft.getToasts().clear();
            guiHidden = minecraft.options.hideGui;
            minecraft.options.hideGui = true;
            minecraft.player.setXRot(-2.0F);
            minecraft.player.setYRot(0.0F);
            stage(minecraft);
            staged = true;
            tick = 0;
            return;
        }
        tick++;
        if (tick == EARLY_SHOT) {
            pendingEarly = true;
        } else if (tick == LATE_SHOT) {
            pendingLate = true;
            done = true;
        }
    }

    /**
     * The grabs are taken at the end of a drawn frame rather than from the tick: a grab from the tick reads the frame
     * rendered before the particles were added.
     */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (pendingEarly) {
            pendingEarly = false;
            grab("particle_probe_early.png", false);
        }
        if (pendingLate) {
            pendingLate = false;
            grab("particle_probe.png", true);
        }
    }

    private static void grab(String name, boolean last) {
        Minecraft minecraft = Minecraft.getInstance();
        LOGGER.info("particle probe: {} with {}", name, minecraft.particleEngine.countParticles());
        Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), message -> {
            LOGGER.info("particle probe: {}", message.getString());
            if (last) {
                minecraft.execute(() -> minecraft.options.hideGui = guiHidden);
            }
        });
    }

    private static void stage(Minecraft minecraft) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (ParticleType<?> type : ForgeRegistries.PARTICLE_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.PARTICLE_TYPES.getKey(type);
            if (id != null && TTIds.MODID.equals(id.getNamespace())) {
                ids.add(id);
            }
        }
        ids.sort(Comparator.comparing(ResourceLocation::getPath));
        StringBuilder grid = new StringBuilder();
        int skipped = 0;
        for (int index = 0; index < ids.size(); index++) {
            grid.append(index).append('=').append(ids.get(index).getPath()).append(' ');
            ParticleType<?> type = ForgeRegistries.PARTICLE_TYPES.getValue(ids.get(index));
            double x = (index % PER_ROW - (PER_ROW - 1) / 2.0D) * SPACING;
            double y = 2.6D - (index / PER_ROW) * SPACING;
            double px = minecraft.player.getX() + x;
            double py = minecraft.player.getY() + y;
            double pz = minecraft.player.getZ() + DISTANCE;
            ParticleOptions options = optionsFor(type, px, py, pz, minecraft.player.getId());
            if (options == null) {
                skipped++;
                LOGGER.info("particle probe: {} has no sample option", ids.get(index));
                continue;
            }
            // A small ring, so each cell reads as a dot even for particles only a few pixels across.
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4.0D;
                minecraft.level.addParticle(
                        options,
                        px + Math.cos(angle) * 0.12D,
                        py + Math.sin(angle) * 0.12D,
                        pz,
                        0.0D,
                        0.0D,
                        0.0D);
            }
        }
        // Vanilla controls at known spots: if these are missing too, the frame is wrong, not our particles.
        List<ParticleOptions> controls = List.of(ParticleTypes.FLAME, ParticleTypes.CRIT, ParticleTypes.END_ROD);
        for (int i = 0; i < controls.size(); i++) {
            for (int j = 0; j < 4; j++) {
                minecraft.level.addParticle(
                        controls.get(i),
                        minecraft.player.getX() + (i - 1) * 1.2D,
                        minecraft.player.getY() + 2.4D + j * 0.1D,
                        minecraft.player.getZ() + 2.0D,
                        0.0D,
                        0.0D,
                        0.0D);
            }
        }
        LOGGER.info("particle probe: {} types, {} without a sample option; grid: {}", ids.size(), skipped, grid);
    }

    private static ParticleOptions optionsFor(
            ParticleType<?> type, double px, double py, double pz, int entityId) {
        if (type instanceof SimpleParticleType simple) {
            return simple;
        }
        if (type instanceof TTColorParticleType color) {
            return ColorParticleOption.create(color, 0xFF5533);
        }
        ResourceLocation id = ForgeRegistries.PARTICLE_TYPES.getKey(type);
        return id == null ? null : sample(id.getPath(), px, py, pz, entityId);
    }

    /**
     * Builds a sample option from the particle's own record, by convention {@code <Path>ParticleOptions} in the
     * content.particle package. Components are filled by type and name (colour, delay, life, scale, entity id, target
     * position), which covers every option record in the mod without a hand written table.
     */
    private static ParticleOptions sample(String path, double px, double py, double pz, int entityId) {
        Class<?> optionClass;
        try {
            optionClass = Class.forName(
                    "com.leclowndu93150.thaumaturge.content.particle." + camel(path) + "ParticleOptions");
        } catch (ClassNotFoundException missing) {
            return null;
        }
        if (!ParticleOptions.class.isAssignableFrom(optionClass) || !optionClass.isRecord()) {
            return null;
        }
        RecordComponent[] components = optionClass.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        Object[] args = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
            args[i] = sampleValue(components[i].getName(), components[i].getType(), px, py, pz, entityId);
            if (args[i] == null) {
                LOGGER.info("particle probe: {} has no sample for component {}", path, components[i].getName());
                return null;
            }
        }
        try {
            return (ParticleOptions) optionClass.getDeclaredConstructor(types).newInstance(args);
        } catch (ReflectiveOperationException error) {
            LOGGER.info("particle probe: {} could not build its option: {}", path, error.toString());
            return null;
        }
    }

    private static Object sampleValue(String name, Class<?> type, double px, double py, double pz, int entityId) {
        if (type == int.class) {
            if (name.contains("color")) return 0xFF7A3C;
            if (name.contains("delay")) return 4;
            if (name.contains("life") || name.contains("duration") || name.contains("age")) return 40;
            if (name.contains("seed")) return 7;
            if (name.contains("entity")) return entityId;
            return 0;
        }
        if (type == float.class) {
            if (name.contains("alpha")) return 1.0F;
            if (name.contains("scale") || name.contains("radius")) return 1.0F;
            if (name.contains("lift")) return 0.2F;
            return 0.0F;
        }
        if (type == double.class) {
            if (name.equals("tx")) return px;
            if (name.equals("ty")) return py;
            if (name.equals("tz")) return pz;
            return 0.0D;
        }
        if (type == boolean.class) {
            return Boolean.TRUE;
        }
        if (type == Direction.class) {
            return Direction.UP;
        }
        if (type == BlockState.class) {
            return Blocks.STONE.defaultBlockState();
        }
        if (type == ItemStack.class) {
            return new ItemStack(Items.AMETHYST_SHARD);
        }
        return null;
    }

    private static String camel(String path) {
        StringBuilder out = new StringBuilder();
        for (String part : path.split("_")) {
            if (!part.isEmpty()) {
                out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return out.toString();
    }
}
