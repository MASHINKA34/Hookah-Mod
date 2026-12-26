package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/** The bowl and tray occupy the next block cell. All item storage and actions belong to the base. */
public final class HookahUpperBlock extends Block {
    public static final MapCodec<HookahUpperBlock> CODEC = simpleCodec(HookahUpperBlock::new);

    public HookahUpperBlock(Properties properties) { super(properties); }

    @Override
    protected MapCodec<HookahUpperBlock> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    // The thin tray and bowl never cover a full face. Light workers must not
    // load the base chunk via getShape while the server is waiting for them.
    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockState base = level.getBlockState(pos.below());
        return base.is(ModBlocks.HOOKAH.get()) ? HookahBlock.geometry(base).upper() : Shapes.empty();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !neighbor.is(ModBlocks.HOOKAH.get())
                ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos posBelow = pos.below();
        BlockState base = level.getBlockState(posBelow);
        if (!base.is(ModBlocks.HOOKAH.get()) || !level.mayInteract(player, posBelow)) return ItemInteractionResult.FAIL;
        return base.useItemOn(stack, level, player, hand, hit.withPosition(posBelow));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos posBelow = pos.below();
        BlockState base = level.getBlockState(posBelow);
        if (!base.is(ModBlocks.HOOKAH.get()) || !level.mayInteract(player, posBelow)) return InteractionResult.FAIL;
        return base.useWithoutItem(level, player, hit.withPosition(posBelow));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        BlockPos posBelow = pos.below();
        BlockState base = level.getBlockState(posBelow);
        return base.is(ModBlocks.HOOKAH.get()) ? ModBlocks.HOOKAH.get().stackForState(base) : ItemStack.EMPTY;
    }

    public static void checkBaseBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().is(ModBlocks.HOOKAH_UPPER.get()) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        BlockPos base = event.getPos().below();
        if (!player.serverLevel().getBlockState(base).is(ModBlocks.HOOKAH.get())) return;
        boolean allowed = com.hookahmod.PlatformHooks.allowBaseBreak(player, base);
        if (!allowed) event.setCanceled(true);
        HookahMod.LOGGER.debug("Checked upper hookah break player={} base={} allowed={}", player.getUUID(), base, allowed);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        return state; // The base owns the destroy effects and the packed creative drop.
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean harvest, FluidState fluid) {
        if (level.isClientSide || !level.getBlockState(pos.below()).is(ModBlocks.HOOKAH.get())) {
            return super.onDestroyedByPlayer(state, level, pos, player, harvest, fluid);
        }
        // Survival supplies the pre-mining tool to playerDestroy. Keep the inventory alive until that callback.
        return (harvest && !player.isCreative()) || removeBase(level, pos.below(), player, false, ItemStack.EMPTY);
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
        BlockState original = block.playerWillDestroy(level, pos, state, player);
        boolean removed = original.onDestroyedByPlayer(level, pos, player, harvest, level.getFluidState(pos));
        if (removed) {
            block.destroy(level, pos, original);
            if (harvest) block.playerDestroy(level, player, pos, original, inventory, tool);
        }
        HookahMod.LOGGER.debug("Broke hookah from upper cell player={} base={} harvest={} removed={}", player.getUUID(), pos, harvest, removed);
        return removed;
    }
}
