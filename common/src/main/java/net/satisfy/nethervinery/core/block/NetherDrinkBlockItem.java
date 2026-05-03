package net.satisfy.nethervinery.core.block;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.nethervinery.core.block.entity.NetherStorageBlockEntity;
import net.satisfy.vinery.core.components.WineYearComponent;
import net.satisfy.vinery.core.registry.DataComponentRegistry;
import net.satisfy.vinery.core.registry.ObjectRegistry;
import net.satisfy.vinery.core.util.GeneralUtil;
import net.satisfy.vinery.core.util.WineYears;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class NetherDrinkBlockItem extends BlockItem {
    private int baseDuration;
    private final boolean scaleDurationWithAge;
    private Supplier<Holder<MobEffect>> effectSupplier;
    private int baseAmplifier;

    public NetherDrinkBlockItem(Block block, Properties settings, int baseDuration, boolean scaleDurationWithAge) {
        super(block, settings);
        this.baseDuration = baseDuration;
        this.scaleDurationWithAge = scaleDurationWithAge;
        this.effectSupplier = null;
        this.baseAmplifier = 0;
    }

    public void setEffectSupplier(Supplier<Holder<MobEffect>> effectSupplier, int baseDuration, int baseAmplifier) {
        this.effectSupplier = effectSupplier;
        this.baseDuration = baseDuration;
        this.baseAmplifier = baseAmplifier;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        if (!Objects.requireNonNull(context.getPlayer()).isCrouching()) {
            return null;
        }
        BlockState blockState = this.getBlock().getStateForPlacement(context);
        return blockState != null && this.canPlace(context, blockState) ? blockState : null;
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos blockPos, Level level, @Nullable Player player, ItemStack itemStack, BlockState blockState) {
        if (level.getBlockEntity(blockPos) instanceof NetherStorageBlockEntity wineEntity) {
            wineEntity.setStack(0, itemStack.copyWithCount(1));
        }
        return super.updateCustomBlockEntityTag(blockPos, level, player, itemStack, blockState);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Level world = context.registries() != null ? getLevel() : null;
        if (effectSupplier != null) {
            Holder<MobEffect> effectHolder = effectSupplier.get();
            MobEffect effect = effectHolder.value();
            String effectName = effect.getDisplayName().getString();
            int amplifier = scaleDurationWithAge && world != null ? Math.max(0, WineYears.getEffectLevel(stack, world)) : baseAmplifier;
            String amplifierRoman = amplifier > 0 ? " " + toRoman(amplifier) : "";
            int durationTicks = scaleDurationWithAge && world != null ? Math.max(0, WineYears.getEffectDuration(stack, world)) : baseDuration;
            String formattedDuration = formatDuration(durationTicks);
            String tooltipText = effectName + amplifierRoman + " (" + formattedDuration + ")";
            tooltip.add(Component.literal(tooltipText).withStyle(effect.getCategory().getTooltipFormatting()));
        } else {
            tooltip.add(Component.translatable("effect.none").withStyle(ChatFormatting.GRAY));
        }

        tooltip.add(Component.empty());
        WineYearComponent wineYear = stack.get(DataComponentRegistry.WINE_YEAR.get());
        if (world != null && wineYear != null) {
            int ageYears = Math.max(0, WineYears.getWineAgeYears(stack, world));
            int ageDays = WineYears.getWineAgeDays(stack, world);
            tooltip.add(Component.translatable("tooltip.vinery.age", ageYears).withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.empty());
            int daysPerUpgrade = Math.max(1, wineYear.daysPerYear() * Math.max(1, wineYear.yearsPerEffectLevel()));
            int daysToNextUpgrade = daysPerUpgrade - (ageDays % daysPerUpgrade);
            tooltip.add(Component.translatable("tooltip.vinery.next_upgrade", daysToNextUpgrade).withStyle(style -> style.withColor(TextColor.fromRgb(0x93c47d))));
        }
    }

    private Level getLevel() {
        return Minecraft.getInstance().level;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && effectSupplier != null) {
            if (itemStack.get(DataComponentRegistry.WINE_YEAR.get()) == null) {
                WineYears.setWineYear(itemStack, level);
            }

            int durationTicks = scaleDurationWithAge ? Math.max(0, WineYears.getEffectDuration(itemStack, level)) : baseDuration;
            int amplifier = scaleDurationWithAge ? Math.max(0, WineYears.getEffectLevel(itemStack, level)) : baseAmplifier;
            Holder<MobEffect> effectHolder = effectSupplier.get();
            MobEffect effect = effectHolder.value();
            Holder<MobEffect> registryHolder = level.registryAccess()
                    .registryOrThrow(Registries.MOB_EFFECT)
                    .wrapAsHolder(effect);
            livingEntity.addEffect(new MobEffectInstance(registryHolder, durationTicks, amplifier));
        }

        itemStack.shrink(1);
        return GeneralUtil.convertStackAfterFinishUsing(livingEntity, itemStack, ObjectRegistry.WINE_BOTTLE.get(), this);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        return ItemUtils.startUsingInstantly(level, player, interactionHand);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level world, Player player) {
        super.onCraftedBy(stack, world, player);
        if (!world.isClientSide) {
            WineYears.setWineYear(stack, world);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (!world.isClientSide && stack.get(DataComponentRegistry.WINE_YEAR.get()) == null) {
            WineYears.setWineYear(stack, world);
        }
    }

    private String toRoman(int number) {
        return switch (number) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(number);
        };
    }

    private String formatDuration(int ticks) {
        int totalSeconds = ticks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
