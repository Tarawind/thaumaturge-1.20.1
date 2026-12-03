package com.leclowndu93150.thaumaturge;

import java.lang.reflect.Field;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/**
 * Bootstraps the vanilla registries before JUnit discovers a single test.
 *
 * <p>The upstream 1.21 project runs these tests through NeoForge's {@code unitTest} extension, which does this for it.
 * Without it, touching {@code BuiltInRegistries} - directly or through a static field like
 * {@code IResearchCategory.REGISTRY_KEY} - throws "Not bootstrapped" during class initialisation and takes every test
 * in that class with it.
 *
 * <p>{@code Bootstrap.bootStrap()} itself cannot be used here: Forge patches it to finish by initialising its network
 * stack, which needs the mod loader and fails in a plain test JVM with "Could not start Gradle Test Executor". The
 * vanilla registries are therefore bootstrapped directly, after flipping the flag the registry constructors check.
 * Registered through {@code META-INF/services}, so this runs before any test class is initialised.
 */
public final class TestBootstrap implements LauncherSessionListener {

    static {
        try {
            SharedConstants.tryDetectVersion();
            Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
            bootstrapped.setAccessible(true);
            bootstrapped.setBoolean(null, true);
            BuiltInRegistries.bootStrap();
        } catch (ReflectiveOperationException | RuntimeException error) {
            throw new IllegalStateException("could not bootstrap the registries for the test JVM", error);
        }
    }

    @Override
    public void launcherSessionOpened(LauncherSession session) {
        // Bootstrapping happens in the static initialiser, which the service loader runs before discovery.
    }
}
