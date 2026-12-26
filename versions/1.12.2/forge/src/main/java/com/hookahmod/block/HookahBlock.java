package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.hookahmod.PlatformHooks;
import com.hookahmod.integration.KingdomsIntegration;
import com.hookahmod.item.HookahHoseItem;
import com.hookahmod.item.HookahTier;
import com.hookahmod.item.TieredHookahItem;
import com.hookahmod.registry.ModItems;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.chunk.Chunk;

import java.util.Random;

public class HookahBlock extends ShapedBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool HAS_COAL = PropertyBool.create("has_coal");
    public static final PropertyEnum<HookahTier> TIER = PropertyEnum.create("tier", HookahTier.class);

    public HookahBlock() {
        super(MapColor.IRON, 2.5F);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH)
                .withProperty(HAS_COAL, false).withProperty(TIER, HookahTier.NORMAL));
    }

    @Override protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, HAS_COAL, TIER);
    }

    // Metadata only has four bits. The tile owns the tier, including when a chunk is reloaded.
    @Override public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(HAS_COAL) ? 4 : 0);
    }

    @Override public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(HAS_COAL, (meta & 4) != 0);
    }

    @Override public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        var tile = level instanceof ChunkCache cache ? cache.getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK)
                : level.getTileEntity(pos);
        return tile instanceof HookahBlockEntity be ? state.withProperty(TIER, be.material()) : state;
    }

    public static HookahShape geometry(IBlockState state) {
        return HookahShape.of(state.getValue(FACING), state.getValue(HAS_COAL));
    }

    @Override HookahShape.CellShape shape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return geometry(state).lower();
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World level, IBlockState state) { return new HookahBlockEntity(); }
    public boolean supportsWearing() { return true; }
    public boolean hasDynamicParts() { return true; }

    @Override public boolean canPlaceBlockAt(World level, BlockPos pos) {
        return super.canPlaceBlockAt(level, pos) && (!hasDynamicParts()
                || (pos.getY() + 1 < level.getHeight() && level.isAirBlock(pos.up())));
    }

    @Override public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing side, float x, float y,
                                                      float z, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, EntityLivingBase entity, ItemStack stack) {
        if (level.getTileEntity(pos) instanceof HookahBlockEntity be) {
            be.install(stack.getItem() instanceof TieredHookahItem item ? item.tier() : HookahTier.NORMAL);
            if (!level.isRemote) be.loadItemsFromStack(stack);
        }
    }

    @Override public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        if (!level.isRemote && hasDynamicParts()) ensureUpper(level, pos);
    }

    @Override public void neighborChanged(IBlockState state, World level, BlockPos pos, Block changed, BlockPos from) {
        if (!level.isRemote && hasDynamicParts() && pos.up().equals(from) && level.isAirBlock(from)) {
            level.scheduleUpdate(pos, this, 1);
        }
    }

    @Override public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (hasDynamicParts()) ensureUpper(level, pos);
    }

    private static void ensureUpper(World level, BlockPos pos) {
        BlockPos above = pos.up();
        if (above.getY() < level.getHeight() && level.isAirBlock(above)) {
            boolean placed = level.setBlockState(above, ModBlocks.HOOKAH_UPPER.get().getDefaultState(), 3);
            HookahMod.LOGGER.debug("Installed upper hookah base={} upper={} placed={}", pos, above, placed);
        }
    }

    @Override public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player,
                                              EnumHand hand, EnumFacing face, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        if (!(level.getTileEntity(pos) instanceof HookahBlockEntity be)) {
            return false;
        }
        if (stack.getItem() instanceof HookahHoseItem hose) {
            if (level.isRemote) return true;
            if (be.getHoseType().isPresent()) {
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.hose_already_installed"), true);
                return true;
            }
            be.setHoseType(hose.getHoseType());
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            return true;
        }
        return useWithoutItem(state, level, pos, player);
    }

    private boolean useWithoutItem(IBlockState state, World level, BlockPos pos, EntityPlayer player) {
        if (!(level.getTileEntity(pos) instanceof HookahBlockEntity be)) return false;
        if (player.isSneaking() && supportsWearing()) {
            if (level.isRemote) return true;
            if (!(player instanceof EntityPlayerMP sp) || !sp.isEntityAlive() || sp.isSpectator()
                    || !sp.capabilities.allowEdit || !level.isBlockModifiable(sp, pos)
                    || !KingdomsIntegration.canMoveHookahBlock(sp, pos)
                    || !KingdomsIntegration.canEquipHookah(sp)) {
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.protected_area"), true);
                return true;
            }
            if (!player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty()) {
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.chest_slot_occupied"), true);
                return true;
            }

            if (PlatformHooks.cancelPickup(level, pos, state, sp)) {
                return false;
            }
            if (level.getTileEntity(pos) != be || level.getBlockState(pos) != state
                    || !player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty()) {
                return false;
            }

            ItemStack stack = stackForState(be.getBlockState());
            be.saveItemsToStack(stack);
            if (!level.setBlockToAir(pos)) return false;
            be.clearItemsForPickup();
            player.setItemStackToSlot(EntityEquipmentSlot.CHEST, stack);
            player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.worn"), true);
            return true;
        }
        if (level.isRemote) return true;
        if (player instanceof EntityPlayerMP sp) {
            long start = System.nanoTime();
            var menuId = PlatformHooks.openMenu(sp, pos);
            HookahMod.LOGGER.debug("Placed hookah menu player={} pos={} tier={} heldItem={} activePlayer={} menuId={} durationMs={}",
                    sp.getUniqueID(), pos, be.material(), sp.getHeldItemMainhand().getItem(), be.getActivePlayerUuid(),
                    menuId, (System.nanoTime() - start) / 1_000_000);
        }
        return true;
    }

    protected ItemStack stackForState(IBlockState state) {
        return switch (state.getValue(TIER)) {
            case LEATHER -> new ItemStack(ModItems.HOOKAH_LEATHER.get());
            case GOLD -> new ItemStack(ModItems.HOOKAH_GOLD.get());
            case IRON -> new ItemStack(ModItems.HOOKAH_IRON.get());
            case DIAMOND -> new ItemStack(ModItems.HOOKAH_DIAMOND.get());
            default -> new ItemStack(ModItems.HOOKAH.get());
        };
    }

    @Override public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World level, BlockPos pos, EntityPlayer player) {
        return stackForState(getActualState(state, level, pos));
    }

    @Override public void getDrops(NonNullList<ItemStack> drops, IBlockAccess level, BlockPos pos, IBlockState state, int fortune) {
        ItemStack stack = stackForState(getActualState(state, level, pos));
        if (level.getTileEntity(pos) instanceof HookahBlockEntity be) be.saveItemsToStack(stack);
        drops.add(stack);
        HookahMod.LOGGER.debug("Packed broken hookah pos={} item={}", pos, stack.getItem());
    }

    @Override public boolean removedByPlayer(IBlockState state, World level, BlockPos pos, EntityPlayer player, boolean harvest) {
        if (harvest && !player.isCreative()) return true;
        if (!level.isRemote && player.isCreative() && level.getTileEntity(pos) instanceof HookahBlockEntity be
                && !be.getInventory().isEmpty()) {
            ItemStack stack = stackForState(be.getBlockState());
            be.saveItemsToStack(stack);
            InventoryHelper.spawnItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
        return super.removedByPlayer(state, level, pos, player, harvest);
    }

    @Override public void harvestBlock(World level, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity be, ItemStack tool) {
        super.harvestBlock(level, player, pos, state, be, tool);
        level.setBlockToAir(pos);
    }

    @Override public void breakBlock(World level, BlockPos pos, IBlockState state) {
        if (PlatformHooks.shouldReleaseOnRemoval(level) && level.getTileEntity(pos) instanceof HookahBlockEntity be) {
            be.releaseMouthpiece();
        }
        super.breakBlock(level, pos, state);
        if (!level.isRemote && hasDynamicParts() && level.getBlockState(pos.up()).getBlock() == ModBlocks.HOOKAH_UPPER.get()) {
            level.setBlockToAir(pos.up());
        }
    }
}
