package net.satisfy.nethervinery.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.nethervinery.core.block.entity.NetherLatticeBlockEntity;
import net.satisfy.vinery.core.block.LatticeBlock;
import net.satisfy.vinery.core.item.GrapeBushSeedItem;
import net.satisfy.vinery.core.util.GrapeType;
import org.jetbrains.annotations.NotNull;

public class NetherLatticeBlock extends LatticeBlock {
    private static final SoundEvent BREAK_SOUND_EVENT = SoundEvents.SWEET_BERRY_BUSH_BREAK;
    private static final SoundEvent PLACE_SOUND_EVENT = SoundEvents.SWEET_BERRY_BUSH_PLACE;

    public NetherLatticeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        int age = state.getValue(AGE);

        if (stack.getItem() instanceof AxeItem) {
            BlockState newState = state.setValue(SUPPORT, !state.getValue(SUPPORT));
            BlockState updateState = getConnection(newState, world, pos);
            world.setBlock(pos, updateState, 3);
            return ItemInteractionResult.SUCCESS;
        }

        if (stack.getItem() instanceof GrapeBushSeedItem seedItem) {
            GrapeType type = seedItem.getType();
            if (age == 0 && type.isLattice()) {
                BlockState newState = withAge(state, 1, type);
                world.setBlock(pos, newState, 3);

                BlockEntity blockEntity = world.getBlockEntity(pos);
                if (blockEntity instanceof NetherLatticeBlockEntity lattice) {
                    lattice.setAge(1);
                    lattice.setGrapeType(type);
                }

                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                world.playSound(null, pos, PLACE_SOUND_EVENT, SoundSource.BLOCKS, 1.0F, 1.0F);
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (age > 0 && stack.getItem() == Items.SHEARS) {
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            if (age > 2) {
                dropGrapes(world, state, pos, hit.getDirection());
            }
            dropGrapeSeeds(world, state, pos, hit.getDirection());
            world.setBlock(pos, state.setValue(AGE, 0), 3);

            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof NetherLatticeBlockEntity lattice) {
                lattice.setAge(0);
            }

            world.playSound(player, pos, BREAK_SOUND_EVENT, SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.SUCCESS;
        }

        if (age > 2) {
            dropGrapes(world, state, pos, hit.getDirection());
            world.setBlock(pos, state.setValue(AGE, 1), 3);

            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof NetherLatticeBlockEntity lattice) {
                lattice.setAge(1);
            }

            world.playSound(player, pos, BREAK_SOUND_EVENT, SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) >= 98 || isMature(state)) {
            return;
        }

        int age = state.getValue(AGE);
        GrapeType type = state.getValue(GRAPE);
        BlockState newState = withAge(state, age + 1, type);
        world.setBlock(pos, newState, UPDATE_CLIENTS);

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof NetherLatticeBlockEntity lattice) {
            lattice.setAge(age + 1);
            lattice.setGrapeType(type);
        }

        super.randomTick(state, world, pos, random);
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new NetherLatticeBlockEntity(pos, state);
    }
}