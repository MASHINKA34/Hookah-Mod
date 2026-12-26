package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** The bowl and tray occupy the next block cell. All item storage and actions belong to the base. */
public final class HookahUpperBlock extends Block {

    public HookahUpperBlock(Properties properties) { super(properties); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    // The thin tray and bowl never cover a full face. Light workers must not
    // load the base chunk via getShape while the server is waiting for them.
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockState base = level.getBlockState(pos.below());
        return base.is(ModBlocks.HOOKAH.get()) ? HookahBlock.geometry(base).upper() : Shapes.empty();
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !neighbor.is(ModBlocks.HOOKAH.get())
                ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockPos posBelow = pos.below();
        BlockState base = level.getBlockState(posBelow);
        if (!base.is(ModBlocks.HOOKAH.get()) || !level.mayInteract(player, posBelow)) return InteractionResult.FAIL;
        return base.use(level, player, hand, hit.withPosition(posBelow));
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos posBelow = pos.below();
        BlockState base = level.getBlockState(posBelow);
        return base.is(ModBlocks.HOOKAH.get()) ? ModBlocks.HOOKAH.get().stackForState(base) : ItemStack.EMPTY;
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) removeBase(level, pos.below(), player, false, ItemStack.EMPTY);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity ignored, ItemStack tool) {
        removeBase(level, pos.below(), player, true, tool);
    }

    private static boolean removeBase(Level level, BlockPos pos, Player player, boolean harvest, ItemStack tool) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.HOOKAH.get())) return false;
        var block = state.getBlock();
        BlockEntity inventory = level.getBlockEntity(pos);
        block.playerWillDestroy(level, pos, state, player);
        boolean removed = level.removeBlock(pos, false);
        if (removed) {
            block.destroy(level, pos, state);
            if (harvest) block.playerDestroy(level, player, pos, state, inventory, tool);
        }
        HookahMod.LOGGER.debug("Broke hookah from upper cell player={} base={} harvest={} removed={}", player.getUUID(), pos, harvest, removed);
        return removed;
    }
}
