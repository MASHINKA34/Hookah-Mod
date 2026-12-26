package com.hookahmod.menu;

import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.item.AbstractTobaccoItem;
import com.hookahmod.item.HookahHoseItem;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModItems;
import com.hookahmod.smoking.HookahHost;
import net.minecraft.util.math.BlockPos;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import javax.annotation.Nullable;

import java.util.UUID;

public class HookahMenu extends Container {

    public static final int HOSE_SLOT_X = 76;
    public static final int HOSE_SLOT_Y = 42;

    public static final int CONSUME_ROW_Y = 85;
    public static final int TOBACCO_X = 35;
    public static final int COAL_X = 76;
    public static final int WATER_X = 117;

    public static final int INV_ROW_Y = 162;
    public static final int INV_HOTBAR_Y = 218;

    private final BlockPos pos;
    private final IInventory container;
    private final HookahBlockEntity blockEntity;
    private final boolean wearable;
    private final UUID wearerUuid;
    private final EntityPlayer menuPlayer;
    private int usageStatus;

    public HookahMenu(InventoryPlayer playerInv, BlockPos pos) {
        this.pos = pos;
        TileEntity be = playerInv.player.world.getTileEntity(pos);
        this.blockEntity = (be instanceof HookahBlockEntity hbe) ? hbe : null;
        this.container = (blockEntity != null) ? blockEntity.getInventory() : new InventoryBasic("hookahmod", false, HookahBlockEntity.SLOT_COUNT);
        this.wearable = false;
        this.wearerUuid = null;
        this.menuPlayer = playerInv.player;

        addHookahSlots();
        addPlayerSlots(playerInv);
    }

    public HookahMenu(InventoryPlayer playerInv, UUID wearerUuid) {
        this.pos = BlockPos.ORIGIN;
        this.blockEntity = null;
        this.wearable = true;
        this.wearerUuid = wearerUuid;
        this.menuPlayer = playerInv.player;
        EntityPlayer wearer = playerInv.player.getUniqueID().equals(wearerUuid)
                ? playerInv.player
                : playerInv.player.world.getPlayerEntityByUUID(wearerUuid);
        ItemStack stack = wearer == null ? ItemStack.EMPTY : wearer.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        this.container = !playerInv.player.world.isRemote && WornHookah.isHookahStack(stack)
                ? WornHookah.containerFor(stack, wearer)
                : new InventoryBasic("hookahmod", false, HookahBlockEntity.SLOT_COUNT);

        addHookahSlots();
        addPlayerSlots(playerInv);
    }

    private int usage() {
        if (menuPlayer.world.isRemote) return usageStatus;
        UUID active = getActivePlayerUuid();
        return active == null ? 0 : active.equals(menuPlayer.getUniqueID()) ? 1 : 2;
    }

    @Override public void addListener(net.minecraft.inventory.IContainerListener listener) {
        super.addListener(listener);
        listener.sendWindowProperty(this, 0, usage());
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int updated = usage();
        if (updated != usageStatus) {
            usageStatus = updated;
            for (var listener : listeners) listener.sendWindowProperty(this, 0, updated);
            com.hookahmod.HookahMod.LOGGER.debug("Updated hookah menu player={} window={} usage={}",
                    menuPlayer.getUniqueID(), windowId, updated);
        }
    }

    @Override public void updateProgressBar(int id, int value) {
        if (id == 0) usageStatus = value;
    }

    private void addHookahSlots() {
        this.addSlotToContainer(new HoseSlot(container, HookahBlockEntity.SLOT_HOSE, HOSE_SLOT_X, HOSE_SLOT_Y, this::isInUse));
        this.addSlotToContainer(new FilteredSlot(container, HookahBlockEntity.SLOT_TOBACCO, TOBACCO_X, CONSUME_ROW_Y, ModItems.HOOKAH_TOBACCO.get(), stack -> stack.getItem() instanceof AbstractTobaccoItem));
        this.addSlotToContainer(new FilteredSlot(container, HookahBlockEntity.SLOT_COAL, COAL_X, CONSUME_ROW_Y, ModItems.HOOKAH_CHARCOAL.get()));
        this.addSlotToContainer(new FilteredSlot(
                container,
                HookahBlockEntity.SLOT_WATER,
                WATER_X,
                CONSUME_ROW_Y,
                ModItems.HOOKAH_WATER_BOTTLE.get(),
                stack -> stack.getItem().equals(ModItems.HOOKAH_WATER_BOTTLE.get()) || stack.getItem().equals(ModItems.WHITE_MONSTER.get())
        ));
    }

    private void addPlayerSlots(InventoryPlayer playerInv) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, INV_ROW_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, INV_HOTBAR_Y));
        }
    }

    public BlockPos getPos() { return pos; }

    public boolean isWearable() { return wearable; }

    public UUID getWearerUuid() { return wearerUuid; }

    @Nullable
    public HookahBlockEntity getBlockEntity() { return blockEntity; }

    public HookahHoseType getHoseType() {
        if (blockEntity != null) return blockEntity.getHoseType();
        ItemStack hoseStack = container.getStackInSlot(HookahBlockEntity.SLOT_HOSE);
        if (hoseStack.getItem() instanceof HookahHoseItem hose) return hose.getHoseType();
        return HookahHoseType.NONE;
    }

    public boolean isInUse() {
        return usage() != 0;
    }

    public boolean isInUseByMe() {
        return usage() == 1;
    }

    public UUID getActivePlayerUuid() {
        if (blockEntity != null) return blockEntity.getActivePlayerUuid();
        ItemStack stack = getWearerStack();
        return WornHookah.isHookahStack(stack) ? WornHookah.getActivePlayerUuid(stack) : null;
    }

    public boolean hasAllConsumables() {
        return HookahHost.hasAllConsumables(container::getStackInSlot);
    }

    private ItemStack getWearerStack() {
        if (!wearable || wearerUuid == null) return ItemStack.EMPTY;
        EntityPlayer wearer = menuPlayer.getUniqueID().equals(wearerUuid)
                ? menuPlayer
                : menuPlayer.world.getPlayerEntityByUUID(wearerUuid);
        return wearer == null ? ItemStack.EMPTY : wearer.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = this.inventorySlots.get(slotIndex);
        if (!slot.getHasStack() || !slot.canTakeStack(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        int containerSize = HookahBlockEntity.SLOT_COUNT;
        if (slotIndex < containerSize) {
            if (!this.mergeItemStack(stack, containerSize, this.inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (stack.getItem() instanceof com.hookahmod.item.HookahHoseItem) {
                if (inventorySlots.get(HookahBlockEntity.SLOT_HOSE).isItemValid(stack)
                        && this.mergeItemStack(stack, HookahBlockEntity.SLOT_HOSE, HookahBlockEntity.SLOT_HOSE + 1, false)) {
                    if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
                    return copy;
                }
            }
            int target = -1;
            if (stack.getItem() instanceof AbstractTobaccoItem) target = HookahBlockEntity.SLOT_TOBACCO;
            else if (stack.getItem().equals(ModItems.HOOKAH_CHARCOAL.get())) target = HookahBlockEntity.SLOT_COAL;
            else if (stack.getItem().equals(ModItems.HOOKAH_WATER_BOTTLE.get()) || stack.getItem().equals(ModItems.WHITE_MONSTER.get())) target = HookahBlockEntity.SLOT_WATER;
            if (target == -1 || !this.mergeItemStack(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (wearable) {
            return player.getUniqueID().equals(wearerUuid)
                    && WornHookah.isHookahStack(player.getItemStackFromSlot(EntityEquipmentSlot.CHEST))
                    && (player.world.isRemote || container.isUsableByPlayer(player));
        }
        return player.world.isRemote || blockEntity != null && container.isUsableByPlayer(player);
    }
}
