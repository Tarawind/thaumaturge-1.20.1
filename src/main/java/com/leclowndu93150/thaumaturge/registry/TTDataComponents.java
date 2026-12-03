package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.api.items.ChargeProfile;
import com.leclowndu93150.thaumaturge.api.labyrinth.MazeId;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.wands.WandVis;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeData;
import com.leclowndu93150.thaumaturge.content.casters.CasterArea;
import com.leclowndu93150.thaumaturge.content.casters.SocketedFocus;
import com.leclowndu93150.thaumaturge.content.equipment.InfusionEnchantments;
import com.leclowndu93150.thaumaturge.content.essentia.EssentiaContentsComponent;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.item.CelestialBody;
import com.leclowndu93150.thaumaturge.content.legacy.LegacyFocusPackage;
import com.leclowndu93150.thaumaturge.content.legacy.LegacyIds;
import com.leclowndu93150.thaumaturge.content.research.link.LinkBinding;
import com.leclowndu93150.thaumaturge.content.research.note.ResearchNoteData;
import com.leclowndu93150.thaumaturge.content.research.share.ShareBinding;
import com.leclowndu93150.thaumaturge.content.wands.WandParts;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import com.leclowndu93150.thaumaturge.port.DataComponentType;
import net.minecraft.core.registries.Registries;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import com.leclowndu93150.thaumaturge.port.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

public final class TTDataComponents {
    public static final DataComponentType<AspectList> ASPECTS =
            new DataComponentType<>("aspects", AspectList.CODEC);

    public static final DataComponentType<EssentiaList> ESSENTIA_CONTENTS =
            new DataComponentType<>("essentia_contents", EssentiaContentsComponent.CODEC);

    public static final DataComponentType<ResourceKey<IAspect>> ASPECT_FILTER =
            new DataComponentType<>("aspect_filter", LegacyIds.ASPECT_KEY_CODEC);

    public static final DataComponentType<CelestialBody> CELESTIAL_BODY =
            new DataComponentType<>("celestial_body", CelestialBody.CODEC);

    public static final DataComponentType<AspectInstance> CRYSTAL_ASPECT =
            new DataComponentType<>("crystal_aspect", AspectInstance.CODEC);

    public static final DataComponentType<Spell> SPELL =
            new DataComponentType<>("spell", Spell.CODEC);

    public static final DataComponentType<Spell> LEGACY_FOCUS_PACKAGE =
            new DataComponentType<>("focus_package", LegacyFocusPackage.CODEC);

    public static final DataComponentType<SocketedFocus> SOCKETED_FOCUS =
            new DataComponentType<>("socketed_focus", SocketedFocus.CODEC);

    public static final DataComponentType<CasterArea> CASTER_AREA =
            new DataComponentType<>("caster_area", CasterArea.CODEC);

    public static final DataComponentType<MazeId> LABYRINTH_KEY =
            new DataComponentType<>("labyrinth_key", MazeId.CODEC);

    public static final DataComponentType<BlockState> PICKED_BLOCK =
            new DataComponentType<>("picked_block", BlockState.CODEC);

    public static final DataComponentType<Boolean> GRAPPLE_LOADED =
            new DataComponentType<>("grapple_loaded", Codec.BOOL);

    public static final DataComponentType<Integer> CHARGE =
            new DataComponentType<>("charge", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<ChargeProfile> RECHARGEABLE =
            new DataComponentType<>("rechargeable", ChargeProfile.CODEC);

    public static final DataComponentType<InfusionEnchantments> INFUSION_ENCHANTMENTS =
            new DataComponentType<>("infusion_enchantments", InfusionEnchantments.CODEC);

    public static final DataComponentType<Integer> STACK_WARP =
            new DataComponentType<>("warp", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Integer> RUNIC_CHARGE =
            new DataComponentType<>("runic_charge", ExtraCodecs.POSITIVE_INT);

    public static final DataComponentType<Integer> TOOL_ORIENTATION =
            new DataComponentType<>("tool_orientation", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Integer> ENERGY =
            new DataComponentType<>("energy", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<GolemProperties> GOLEM_PROPERTIES =
            new DataComponentType<>("golem_properties", GolemProperties.CODEC);

    public static final DataComponentType<Integer> GOLEM_XP =
            new DataComponentType<>("golem_xp", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Integer> STORED_XP =
            new DataComponentType<>("stored_xp", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Integer> VERDANT_TYPE =
            new DataComponentType<>("verdant_type", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Integer> FORTRESS_MASK =
            new DataComponentType<>("fortress_mask", ExtraCodecs.NON_NEGATIVE_INT);

    public static final DataComponentType<Unit> GOGGLES_UPGRADE =
            new DataComponentType<>("goggles_upgrade", Codec.unit(Unit.INSTANCE));

    public static final DataComponentType<ItemStack> HARNESS_JAR =
            new DataComponentType<>("harness_jar", ItemStack.CODEC);
    public static final DataComponentType<ItemContainerContents> POUCH_CONTENTS =
            new DataComponentType<>("pouch_contents", ItemContainerContents.CODEC);

    public static final DataComponentType<GlobalPos> MIRROR_LINK =
            new DataComponentType<>("mirror_link", GlobalPos.CODEC);

    public static final DataComponentType<ResourceKey<IAspect>> BANNER_ASPECT =
            new DataComponentType<>("banner_aspect", LegacyIds.ASPECT_KEY_CODEC);

    public static final DataComponentType<GlobalPos> ARCANE_KEY_LINK =
            new DataComponentType<>("arcane_key_link", GlobalPos.CODEC);

    public static final DataComponentType<Boolean> NOTE_COMPLETE =
            new DataComponentType<>("note_complete", Codec.BOOL);

    public static final DataComponentType<Boolean> WHIRLWIND_DISABLED =
            new DataComponentType<>("whirlwind_disabled", Codec.BOOL);

    public static final DataComponentType<ResearchNoteData> RESEARCH_NOTE =
            new DataComponentType<>("research_note", ResearchNoteData.CODEC);

    public static final DataComponentType<NodeData> NODE_DATA =
            new DataComponentType<>("node_data", NodeData.CODEC);

    public static final DataComponentType<WandParts> WAND_PARTS =
            new DataComponentType<>("wand_parts", WandParts.CODEC);

    public static final DataComponentType<WandVis> WAND_VIS =
            new DataComponentType<>("wand_vis", LegacyIds.WAND_VIS_CODEC);

    public static final DataComponentType<ShareBinding> SHARE_BINDING =
            new DataComponentType<>("share_binding", ShareBinding.CODEC);

    public static final DataComponentType<LinkBinding> LINK_BINDING =
            new DataComponentType<>("link_binding", LinkBinding.CODEC);

    private TTDataComponents() {}

    /** The port keeps component types in item tags, so there is nothing to register. */
    public static void register(IEventBus modBus) {}
}
