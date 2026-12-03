package com.leclowndu93150.thaumaturge.compat.jei;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.compat.jei.category.ArcaneWorkbenchCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.AspectCompositionCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.AspectFromStacksCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.CrucibleCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.DustTriggerCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.InfernalFurnaceCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.InfusionCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.MultiblockCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.ResearchConstructCategory;
import com.leclowndu93150.thaumaturge.compat.jei.category.ResearchConstructRecipe;
import com.leclowndu93150.thaumaturge.compat.jei.category.SalisMundusCraftingExtension;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientHelper;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import com.leclowndu93150.thaumaturge.content.workbench.SlotCrystalEssentia;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientRenderer;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientType;
import com.leclowndu93150.thaumaturge.content.infernalfurnace.InfernalBonus;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.SalisMundusRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerMultiblockRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSimpleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerTagRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTMenus;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;

/**
 * Every recipe display Thaumaturge has: the three crafting stations, salis mundus transformations and the
 * multiblocks they build, aspect composition, aspect sources, research constructs and infernal furnace bonuses.
 * Lists come from the live recipe manager and datapack registries, so pack recipes show up exactly like shipped ones.
 */
@JeiPlugin
public final class ThaumaturgeJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = new ResourceLocation(TTIds.MODID, "jei");
    /** The live runtime, kept so the in-game checks can read the registered categories back from JEI itself. */
    private static volatile IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    public static IJeiRuntime runtime() {
        return runtime;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        List<IRecipeCategory<?>> categories = new ArrayList<>(9);
        categories.add(new ArcaneWorkbenchCategory(helper));
        categories.add(new CrucibleCategory(helper));
        categories.add(new InfusionCategory(helper));
        categories.add(new DustTriggerCategory(helper));
        categories.add(new MultiblockCategory(helper));
        categories.add(new AspectCompositionCategory(helper, pickIconAspect()));
        categories.add(new AspectFromStacksCategory(helper));
        categories.add(new ResearchConstructCategory(helper));
        categories.add(new InfernalFurnaceCategory(helper));
        registration.addRecipeCategories(categories.toArray(new IRecipeCategory<?>[0]));
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration
                .getCraftingCategory()
                .addCategoryExtension(SalisMundusRecipe.class, recipe -> SalisMundusCraftingExtension.INSTANCE);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return;
        }
        Registry<IAspect> registry = access.registryOrThrow(IAspect.REGISTRY_KEY);
        List<Holder<IAspect>> all = new ArrayList<>(registry.size());
        registry.holders().forEach(all::add);
        registration.register(
                AspectIngredientType.INSTANCE,
                all.stream()
                        .sorted(Comparator.comparingInt(e -> registry.getId(e.value())))
                        .sorted(Comparator.comparing(holder -> !holder.value().isPrimal()))
                        .map(aspect -> new AspectInstance(aspect, 1))
                        .toList(),
                AspectIngredientHelper.INSTANCE,
                AspectIngredientRenderer.INSTANCE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(
                new ItemStack(TTItems.DECONSTRUCTION_TABLE.get()),
                Component.translatable("jei.thaumaturge.deconstruction.info"));

        RecipeManager manager = recipeManager();
        if (manager == null) {
            Thaumaturge.LOGGER.info("JEI: no recipe manager yet, categories will stay empty this pass");
            return;
        }

        List<ArcaneCraftingRecipe> arcane = new ArrayList<>();
        List<CrucibleRecipe> crucible = new ArrayList<>();
        List<InfusionRecipe> infusion = new ArrayList<>();
        List<DustTrigger> trigger = new ArrayList<>();
        List<DustTriggerMultiblockRecipe> multiblock = new ArrayList<>();
        for (Recipe<?> value : manager.getRecipes()) {
            if (value instanceof ArcaneCraftingRecipe recipe) {
                arcane.add(recipe);
            } else if (value instanceof CrucibleRecipe recipe) {
                crucible.add(recipe);
            } else if (value instanceof InfusionRecipe recipe) {
                infusion.add(recipe);
            } else if (value instanceof DustTriggerSimpleRecipe recipe) {
                trigger.add(recipe);
            } else if (value instanceof DustTriggerTagRecipe recipe) {
                trigger.add(recipe);
            } else if (value instanceof DustTriggerMultiblockRecipe recipe) {
                multiblock.add(recipe);
            }
        }
        registration.addRecipes(ArcaneWorkbenchCategory.TYPE, arcane);
        registration.addRecipes(CrucibleCategory.TYPE, crucible);
        registration.addRecipes(InfusionCategory.TYPE, infusion);
        registration.addRecipes(DustTriggerCategory.TYPE, trigger);
        registration.addRecipes(MultiblockCategory.TYPE, multiblock);

        registerAspectCompositions(registration);
        List<ResearchConstructRecipe> constructs = researchConstructs(registration);
        registration.addRecipes(ResearchConstructCategory.TYPE, constructs);
        List<InfernalFurnaceCategory.InfernalBonusWrapper> bonuses = infernalFurnaceBonuses(manager, registration);
        registration.addRecipes(InfernalFurnaceCategory.TYPE, bonuses);
        registerAspectFromStacksPages(registration);
        registerAspectInfoPages(registration);

        Thaumaturge.LOGGER.info(
                "JEI: registered {} arcane workbench, {} crucible, {} infusion, {} dust trigger, {} multiblock,"
                        + " {} aspect composition, {} research construct and {} infernal furnace recipes",
                arcane.size(),
                crucible.size(),
                infusion.size(),
                trigger.size(),
                multiblock.size(),
                aspectCompositionCount(),
                constructs.size(),
                bonuses.size());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(TTBlocks.ARCANE_WORKBENCH.get()), ArcaneWorkbenchCategory.TYPE);
        // The workbench also crafts plain crafting-table recipes, so it is a catalyst for those as well.
        registration.addRecipeCatalyst(new ItemStack(TTBlocks.ARCANE_WORKBENCH.get()), RecipeTypes.CRAFTING);
        registration.addRecipeCatalyst(new ItemStack(TTBlocks.CRUCIBLE.get()), CrucibleCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TTBlocks.INFUSION_MATRIX.get()), InfusionCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TTItems.SALIS_MUNDUS.get()),
                DustTriggerCategory.TYPE,
                MultiblockCategory.TYPE);
        registration.addRecipeCatalyst(
                new ItemStack(TTItems.THAUMONOMICON.get()),
                AspectCompositionCategory.TYPE,
                AspectFromStacksCategory.TYPE,
                ResearchConstructCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TTItems.INFERNAL_FURNACE.get()), InfernalFurnaceCategory.TYPE);
        registration.addRecipeCatalyst(
                new ItemStack(TTItems.SMELTER_BASIC.get()),
                AspectFromStacksCategory.TYPE,
                InfernalFurnaceCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TTItems.SMELTER_THAUMIUM.get()), AspectFromStacksCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TTItems.SMELTER_VOID.get()), AspectFromStacksCategory.TYPE);
    }

    /**
     * JEI's transfer button is what lets a player pull a recipe out of the recipe list and into the workbench. The
     * original 1.21.1 mod registered these handlers; the 1.20.1 port lost them, so the button did nothing here.
     */
    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                new ArcaneWorkbenchTransferHandler(registration.getTransferHelper()), ArcaneWorkbenchCategory.TYPE);
        // The same menu also crafts vanilla crafting recipes, using the same nine grid slots.
        registration.addRecipeTransferHandler(
                MenuArcaneWorkbench.class, TTMenus.ARCANE_WORKBENCH.get(), RecipeTypes.CRAFTING, 1, 9, 17, 36);
    }

    /**
     * Transfers the nine grid ingredients and only the crystal types the workbench is still missing. The workbench menu
     * keeps its grid in slots 1-9 and its six crystal slots in slots 10-15, in {@link MenuArcaneWorkbench#PRIMAL_ORDER}
     * order, so the recipe slots must use that same order or JEI fills the wrong slot.
     */
    private static final class ArcaneWorkbenchTransferHandler
            implements IRecipeTransferHandler<MenuArcaneWorkbench, ArcaneCraftingRecipe> {
        private final IRecipeTransferHandlerHelper helper;
        private final IRecipeTransferHandler<MenuArcaneWorkbench, ArcaneCraftingRecipe> delegate;

        private ArcaneWorkbenchTransferHandler(IRecipeTransferHandlerHelper helper) {
            this.helper = helper;
            this.delegate = helper.createUnregisteredRecipeTransferHandler(new ArcaneWorkbenchTransferInfo());
        }

        @Override
        public Class<? extends MenuArcaneWorkbench> getContainerClass() {
            return MenuArcaneWorkbench.class;
        }

        @Override
        public Optional<MenuType<MenuArcaneWorkbench>> getMenuType() {
            return Optional.of(TTMenus.ARCANE_WORKBENCH.get());
        }

        @Override
        public RecipeType<ArcaneCraftingRecipe> getRecipeType() {
            return ArcaneWorkbenchCategory.TYPE;
        }

        @Override
        public IRecipeTransferError transferRecipe(
                MenuArcaneWorkbench menu,
                ArcaneCraftingRecipe recipe,
                IRecipeSlotsView recipeSlots,
                net.minecraft.world.entity.player.Player player,
                boolean doTransfer,
                boolean maxTransfer) {
            return delegate.transferRecipe(
                    menu, recipe, filteredRecipeSlots(menu, recipe, recipeSlots), player, doTransfer, maxTransfer);
        }

        private IRecipeSlotsView filteredRecipeSlots(
                MenuArcaneWorkbench menu, ArcaneCraftingRecipe recipe, IRecipeSlotsView recipeSlots) {
            List<IRecipeSlotView> inputSlots = recipeSlots.getSlotViews(RecipeIngredientRole.INPUT);
            List<IRecipeSlotView> transferSlots =
                    new ArrayList<>(inputSlots.subList(0, Math.min(9, inputSlots.size())));
            AspectList crystalCost = recipe.crystalCost();
            int recipeSlotIndex = 9;

            for (int i = 0; i < MenuArcaneWorkbench.PRIMAL_ORDER.size(); i++) {
                ResourceKey<IAspect> aspect = MenuArcaneWorkbench.PRIMAL_ORDER.get(i);
                Optional<AspectInstance> cost = crystalCost(crystalCost, aspect);
                if (cost.isPresent()) {
                    if (recipeSlotIndex >= inputSlots.size()) {
                        break;
                    }
                    if (!hasEnoughCrystals(menu.slots.get(10 + i), aspect, cost.get().amount())) {
                        transferSlots.add(inputSlots.get(recipeSlotIndex));
                    }
                    recipeSlotIndex++;
                }
            }
            return helper.createRecipeSlotsView(transferSlots);
        }
    }

    private static final class ArcaneWorkbenchTransferInfo
            implements IRecipeTransferInfo<MenuArcaneWorkbench, ArcaneCraftingRecipe> {
        @Override
        public Class<? extends MenuArcaneWorkbench> getContainerClass() {
            return MenuArcaneWorkbench.class;
        }

        @Override
        public Optional<MenuType<MenuArcaneWorkbench>> getMenuType() {
            return Optional.of(TTMenus.ARCANE_WORKBENCH.get());
        }

        @Override
        public RecipeType<ArcaneCraftingRecipe> getRecipeType() {
            return ArcaneWorkbenchCategory.TYPE;
        }

        @Override
        public boolean canHandle(MenuArcaneWorkbench menu, ArcaneCraftingRecipe recipe) {
            return true;
        }

        @Override
        public List<Slot> getRecipeSlots(MenuArcaneWorkbench menu, ArcaneCraftingRecipe recipe) {
            List<Slot> slots = new ArrayList<>(15);
            slots.addAll(menu.slots.subList(1, 10));
            AspectList crystalCost = recipe.crystalCost();
            for (int i = 0; i < MenuArcaneWorkbench.PRIMAL_ORDER.size(); i++) {
                ResourceKey<IAspect> aspect = MenuArcaneWorkbench.PRIMAL_ORDER.get(i);
                Optional<AspectInstance> cost = crystalCost(crystalCost, aspect);
                if (cost.isPresent()
                        && !hasEnoughCrystals(menu.slots.get(10 + i), aspect, cost.get().amount())) {
                    slots.add(menu.slots.get(10 + i));
                }
            }
            return slots;
        }

        @Override
        public List<Slot> getInventorySlots(MenuArcaneWorkbench menu, ArcaneCraftingRecipe recipe) {
            return menu.slots.subList(17, 53);
        }
    }

    private static Optional<AspectInstance> crystalCost(AspectList costs, ResourceKey<IAspect> aspect) {
        return costs.entries().stream()
                .filter(instance -> instance.aspect().is(aspect))
                .findFirst();
    }

    private static boolean hasEnoughCrystals(Slot slot, ResourceKey<IAspect> aspect, int amount) {
        ItemStack stack = slot.getItem();
        return SlotCrystalEssentia.isValidCrystal(stack, aspect) && stack.getCount() >= amount;
    }

    private static void registerAspectCompositions(IRecipeRegistration registration) {
        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return;
        }
        Registry<IAspect> registry = access.registryOrThrow(IAspect.REGISTRY_KEY);
        List<AspectCompositionCategory.Composition> compositions =
                AspectCompositionCategory.collect(registry.holders().toList());
        registration.addRecipes(AspectCompositionCategory.TYPE, compositions);
    }

    private static void registerAspectInfoPages(IRecipeRegistration registration) {
        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return;
        }
        Registry<IAspect> registry = access.registryOrThrow(IAspect.REGISTRY_KEY);
        registry.holders()
                .forEach(holder -> registration.addIngredientInfo(
                        new AspectInstance(holder, 1),
                        AspectIngredientType.INSTANCE,
                        AspectComponents.description(holder)));
    }

    private static void registerAspectFromStacksPages(IRecipeRegistration registration) {
        registration.addRecipes(
                AspectFromStacksCategory.TYPE,
                aspectFromStacksPages(registration.getIngredientManager().getAllItemStacks()));
    }

    /** One page per aspect listing the items that carry it, split into pages of 36 entries like the book does. */
    static List<AspectFromStacksCategory.Wrapper> aspectFromStacksPages(Collection<ItemStack> allStacks) {
        List<AspectFromStacksCategory.Wrapper> wrappers = new ArrayList<>();
        Map<ItemStack, AspectList> index = new HashMap<>();
        Map<Holder<IAspect>, List<ItemStack>> invertedIndex = new HashMap<>();

        allStacks.forEach(stack -> {
            AspectList aspectList = AspectIndexAccess.of(stack);
            index.put(stack, aspectList);
            aspectList.entries().forEach(instance -> invertedIndex
                    .computeIfAbsent(instance.aspect(), key -> new ArrayList<>())
                    .add(stack));
        });

        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return wrappers;
        }
        Registry<IAspect> registry = access.registryOrThrow(IAspect.REGISTRY_KEY);
        invertedIndex.entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> registry.getId(entry.getKey().value())))
                .sorted(Comparator.comparing(entry -> !entry.getKey().value().isPrimal()))
                .forEach(entry -> {
                    Holder<IAspect> aspect = entry.getKey();
                    List<ItemStack> stacks = entry.getValue().stream()
                            .map(stack -> stack.copyWithCount(index.get(stack).amountOf(aspect)))
                            .filter(Objects::nonNull)
                            .filter(Predicate.not(ItemStack::isEmpty))
                            .sorted(Comparator.comparing(ItemStack::getCount).reversed())
                            .toList();

                    int start = 0;
                    while (start < stacks.size()) {
                        wrappers.add(new AspectFromStacksCategory.Wrapper(
                                aspect, stacks.subList(start, Math.min(start + 36, stacks.size()))));
                        start += 36;
                    }
                });

        return wrappers;
    }

    /**
     * Smelting entries whose item carries infernal furnace bonuses, paired with the vanilla result so the category can
     * show "this smelts into X, and sometimes also drops Y".
     */
    private static List<InfernalFurnaceCategory.InfernalBonusWrapper> infernalFurnaceBonuses(
            RecipeManager manager, IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return List.of();
        }
        List<AbstractCookingRecipe> smelting = new ArrayList<>();
        for (Recipe<?> value : manager.getRecipes()) {
            if (value.getType() == net.minecraft.world.item.crafting.RecipeType.SMELTING
                    && value instanceof AbstractCookingRecipe cooking) {
                smelting.add(cooking);
            }
        }
        List<InfernalFurnaceCategory.InfernalBonusWrapper> bonuses = new ArrayList<>();
        for (ItemStack stack : registration.getIngredientManager().getAllItemStacks()) {
            List<InfernalBonus> itemBonuses = InfernalBonus.DATA_MAP.get(stack.getItemHolder());
            if (itemBonuses == null || itemBonuses.isEmpty()) {
                continue;
            }
            for (AbstractCookingRecipe cooking : smelting) {
                List<Ingredient> ingredients = cooking.getIngredients();
                if (ingredients.isEmpty() || !ingredients.get(0).test(stack)) {
                    continue;
                }
                ItemStack output = cooking.getResultItem(level.registryAccess());
                if (!output.isEmpty()) {
                    bonuses.add(new InfernalFurnaceCategory.InfernalBonusWrapper(
                            Ingredient.of(stack.getItem()), output, itemBonuses));
                    break;
                }
            }
        }
        return bonuses;
    }

    private static List<ResearchConstructRecipe> researchConstructs(IRecipeRegistration registration) {
        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return List.of();
        }
        List<ResearchConstructRecipe> constructs = new ArrayList<>();
        access.registryOrThrow(IResearchEntry.REGISTRY_KEY).holders().forEach(holder -> {
            IResearchEntry entry = holder.value();
            ResourceLocation entryId = holder.key().location();
            for (int stageIndex = 0; stageIndex < entry.stages().size(); stageIndex++) {
                int index = stageIndex;
                entry.stages().get(index).construct().ifPresent(construct -> {
                    boolean duplicate = constructs.stream()
                            .anyMatch(existing -> existing.entryId().equals(entryId)
                                    && existing.construct().equals(construct));
                    if (!duplicate) {
                        constructs.add(new ResearchConstructRecipe(entryId, index, entry, construct));
                    }
                });
            }
        });
        return constructs;
    }

    private static int aspectCompositionCount() {
        RegistryAccess access = clientRegistryAccess();
        return access == null
                ? 0
                : AspectCompositionCategory.collect(
                                access.registryOrThrow(IAspect.REGISTRY_KEY).holders().toList())
                        .size();
    }

    private static @Nullable Holder<IAspect> pickIconAspect() {
        RegistryAccess access = clientRegistryAccess();
        if (access == null) {
            return null;
        }
        Registry<IAspect> registry = access.registryOrThrow(IAspect.REGISTRY_KEY);
        Optional<Holder.Reference<IAspect>> stable = registry.getHolder(TTAspects.PRAECANTATIO);
        if (stable.isPresent()) {
            return stable.get();
        }
        return registry.holders().findFirst().orElse(null);
    }

    /**
     * On a multiplayer client there is no integrated server, but the client still holds every recipe the server synced,
     * so the client level's recipe manager is the right source - and the only one that works in a pack.
     */
    private static @Nullable RecipeManager recipeManager() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            return level.getRecipeManager();
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : server.getRecipeManager();
    }

    public static @Nullable RegistryAccess clientRegistryAccess() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != null) {
            return level.registryAccess();
        }
        Thaumaturge.LOGGER.debug("JEI plugin: client level not available, deferring aspect-dependent registration");
        return null;
    }

    /** Shared helper so the categories cannot drift apart on their recipe type ids. */
    public static <T> RecipeType<T> type(String path, Class<? extends T> recipeClass) {
        return RecipeType.create(TTIds.MODID, path, recipeClass);
    }

    /** Kept so addons and tests can name the plugin id without duplicating it. */
    public static ResourceLocation uid() {
        return UID;
    }
}
