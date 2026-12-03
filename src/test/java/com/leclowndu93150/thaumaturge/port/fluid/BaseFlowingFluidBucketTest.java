package com.leclowndu93150.thaumaturge.port.fluid;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Field;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

/**
 * A fluid whose properties were never given a bucket supplier must answer {@link Items#AIR}, never {@code null}.
 *
 * <p>Forge's {@code ForgeFlowingFluid#getBucket} is {@code bucket != null ? bucket.get() : Items.AIR}, and other mods
 * rely on it. Thermal's fluid encapsulator walks every flowing fluid in the registry, resolves its source and runs
 * {@code new ItemStack(still.getBucket())}; the null flux goo used to answer threw an NPE out of
 * {@code BottlerRecipeManager.refresh} and stopped every new world from loading with Thermal installed.
 *
 * <p>Flux goo is the fluid in that state: {@code TTFluids.props()} never calls {@code .bucket(...)} for it, although
 * the mod ships {@code thaumaturge:flux_goo_bucket}, and upstream 1.21.1 has the same gap. Giving the properties that
 * supplier is a gameplay change (Thermal would gain bucket recipes for flux goo), so the fluid answers AIR instead.
 *
 * <p>A {@code Fluid} cannot be built here — {@code Fluid}'s constructor writes an intrusive holder and the test JVM's
 * registry is frozen — so the assertions target {@link BaseFlowingFluid.Properties} and the delegation through a mock
 * that never runs a constructor.
 */
class BaseFlowingFluidBucketTest {

    private static BaseFlowingFluid.Properties bucketless() {
        return new BaseFlowingFluid.Properties(() -> null, () -> null, () -> null);
    }

    @Test
    void aFluidWithoutABucketSupplierAnswersAir() {
        assertSame(Items.AIR, bucketless().getBucket());
        // Thermal wraps the answer in a stack; an empty one takes its "not a bucket" branch instead of throwing.
        assertTrue(new ItemStack(bucketless().getBucket()).isEmpty());
    }

    @Test
    void aConfiguredBucketIsAnsweredUnchanged() {
        BaseFlowingFluid.Properties properties = bucketless().bucket(() -> Items.WATER_BUCKET);
        assertSame(Items.WATER_BUCKET, properties.getBucket());
        assertFalse(new ItemStack(properties.getBucket()).isEmpty());
    }

    @Test
    void aSupplierThatAnswersNullStillDegradesToAir() {
        assertSame(Items.AIR, bucketless().bucket(() -> null).getBucket());
    }

    @Test
    void theFluidAnswersWithItsProperties() throws Exception {
        BaseFlowingFluid fluid = mock(BaseFlowingFluid.class, CALLS_REAL_METHODS);
        Field properties = BaseFlowingFluid.class.getDeclaredField("properties");
        properties.setAccessible(true);

        properties.set(fluid, bucketless());
        assertSame(Items.AIR, fluid.getBucket());

        properties.set(fluid, bucketless().bucket(() -> Items.WATER_BUCKET));
        assertSame(Items.WATER_BUCKET, fluid.getBucket());
    }
}
