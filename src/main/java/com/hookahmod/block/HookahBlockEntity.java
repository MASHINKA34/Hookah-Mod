package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.item.WhiteMonsterItem;
import com.hookahmod.item.HookahHoseItem;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.item.HookahTier;
import com.hookahmod.item.WornHookah;
import com.hookahmod.event.ActiveSessions;
import com.hookahmod.integration.KingdomsIntegration;
import com.hookahmod.network.HookahSyncPayload;
import com.hookahmod.network.WornHookahSyncPayload;
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.smoking.HookahHost;
import com.hookahmod.smoking.HookahProgress;
import com.hookahmod.smoking.HookahSessions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class HookahBlockEntity extends BlockEntity implements HookahHost {

    public static final int SLOT_HOSE = 0;
    public static final int SLOT_TOBACCO = 1;
    public static final int SLOT_COAL = 2;
    public static final int SLOT_WATER = 3;
    public static final int SLOT_COUNT = 4;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final Container inventory = new HookahContainer(items, this::setChangedAndSync, this);

    @Nullable
    private UUID activePlayerUuid;

    private HookahProgress progress = HookahProgress.EMPTY;

    public HookahBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOOKAH.get(), pos, state);
    }

    public Container getInventory() { return inventory; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server && getBlockState().getBlock() instanceof HookahBlock hookah && hookah.hasDynamicParts()) {
            // Older saves contain only the base. Defer the repair until the chunk is ready.
            if (server.isEmptyBlock(worldPosition.above())) server.scheduleTick(worldPosition, hookah, 1);
        }
    }

    public void saveItemsToStack(ItemStack stack) {
        stack.applyComponents(collectComponents());
    }

    public void loadItemsFromStack(ItemStack stack) {
        applyComponentsFromItemStack(stack);
        progress = HookahProgress.read(stack);
        setChangedAndSync();
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        CustomData data = components().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        components.set(DataComponents.CUSTOM_DATA, WornHookah.withoutActivePlayer(progress.update(data)));
    }

    public void clearItemsForPickup() {
        items.clear();
        setChanged();
    }

    public HookahHoseType getHoseType() {
        ItemStack stack = items.get(SLOT_HOSE);
        if (stack.getItem() instanceof HookahHoseItem hose) return hose.getHoseType();
        return HookahHoseType.NONE;
    }

    public void setHoseType(HookahHoseType type) {
        HookahHoseType previous = getHoseType();
        if (type == HookahHoseType.NONE) {
            items.set(SLOT_HOSE, ItemStack.EMPTY);
        } else {
            items.set(SLOT_HOSE, HookahHoseItem.stackFor(type));
        }
        setChangedAndSync();
        HookahMod.LOGGER.debug("Updated installed hookah hose pos={} previous={} current={}", worldPosition, previous, type);
    }

    public boolean isInUse() { return activePlayerUuid != null; }

    @Nullable
    public UUID getActivePlayerUuid() { return activePlayerUuid; }

    @Override
    public boolean hasAllConsumables() {
        return HookahHost.hasAllConsumables(items::get);
    }

    public boolean tryTakeMouthpiece(ServerPlayer player) {
        return HookahSessions.toggle(player, this);
    }

    public boolean isPlayerInRange(Player player) {
        int length = getHoseType().getMaxLength();
        return player.level() == level && length > 0
                && player.distanceToSqr(Vec3.atCenterOf(worldPosition)) <= (double) length * length;
    }

    public void releaseMouthpiece() {
        if (activePlayerUuid == null) return;
        if (level instanceof ServerLevel server && ActiveSessions.server().unregister(activePlayerUuid, this)) {
            ServerPlayer player = server.getServer().getPlayerList().getPlayer(activePlayerUuid);
            if (player != null) PacketDistributor.sendToPlayer(player, WornHookahSyncPayload.release());
        }
        activePlayerUuid = null;
        setChangedAndSync();
    }

    public void releaseMouthpieceIfHolder(UUID uuid) {
        if (uuid != null && uuid.equals(activePlayerUuid)) releaseMouthpiece();
    }

    public void dropHoseToPlayer(Level lvl, BlockPos pos, @Nullable Player player) {
        ItemStack hose = items.get(SLOT_HOSE);
        if (hose.isEmpty()) return;
        items.set(SLOT_HOSE, ItemStack.EMPTY);
        if (!lvl.isClientSide) {
            if (player != null) {
                if (!player.getInventory().add(hose)) player.drop(hose, false);
            } else {
                net.minecraft.world.Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), hose);
            }
        }
        setChangedAndSync();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) return;
        if (activePlayerUuid == null) return;
        Player player = level.getPlayerByUUID(activePlayerUuid);
        if (player == null || player.isRemoved() || player.isDeadOrDying()
                || !player.level().dimension().equals(level.dimension())) {
            releaseMouthpiece();
            return;
        }
        int maxLength = getHoseType().getMaxLength();
        if (maxLength <= 0) { releaseMouthpiece(); return; }
        double distSq = player.distanceToSqr(Vec3.atCenterOf(pos));
        if (distSq > (double) maxLength * (double) maxLength) {
            releaseMouthpiece();
            player.displayClientMessage(Component.translatable("message.hookahmod.slipped"), true);
        }
    }

    public void applyExhale(ServerPlayer player, float charge) {
        HookahSessions.exhale(player, this, charge);
    }

    // ── HookahHost ──────────────────────────────────────────────────
    @Override
    public Object sessionKey() { return this; }

    @Override
    public HookahHoseType hoseType() { return getHoseType(); }

    @Override
    public HookahTier tier() {
        return getBlockState().hasProperty(HookahBlock.TIER)
                ? getBlockState().getValue(HookahBlock.TIER)
                : HookahTier.NORMAL;
    }

    @Nullable
    @Override
    public UUID activePlayer() { return activePlayerUuid; }

    @Override
    public ItemStack consumable(int slot) { return items.get(slot); }

    @Override
    public boolean canBeUsedBy(ServerPlayer player) {
        return !isRemoved() && player.level() == level && player.isAlive() && !player.isSpectator();
    }

    @Override
    public boolean inRange(Player player) { return isPlayerInRange(player); }

    @Override
    public Vec3 exhaleOrigin() {
        return new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 1.75, worldPosition.getZ() + 0.5);
    }

    @Override
    public BlockPos soundPosition() { return worldPosition; }

    @Override
    public float combatMultiplier(ServerPlayer smoker) {
        return KingdomsIntegration.hookahCombatMultiplier(smoker);
    }

    @Override
    public boolean keepsCharge(ServerPlayer smoker) {
        return KingdomsIntegration.hasHookahMastery(smoker);
    }

    @Override
    public void consumeCharge(ServerPlayer smoker) {
        HookahProgress.Consumption consumed = progress.consume(items);
        progress = consumed.progress();
        if (consumed.emptyCan()) WhiteMonsterItem.giveEmptyCan(smoker);
        if (consumed.itemsChanged()) setChangedAndSync();
        else setChanged();
    }

    @Override
    public void claim(ServerPlayer player) {
        ActiveSessions.server().beginBlock(player, this);
        activePlayerUuid = player.getUUID();
        setChangedAndSync();
    }

    @Override
    public void release() { releaseMouthpiece(); }

    public void clientTick(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof HookahBlock hookah) || !hookah.hasDynamicParts()) return;
        if (items.get(SLOT_COAL).isEmpty()) return;
        if (level.random.nextInt(6) == 0) {
            double px = pos.getX() + 0.35 + level.random.nextDouble() * 0.30;
            double py = pos.getY() + 1.67 + level.random.nextDouble() * 0.09;
            double pz = pos.getZ() + 0.35 + level.random.nextDouble() * 0.30;
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,
                    px, py, pz,
                    (level.random.nextDouble() - 0.5) * 0.01,
                    0.01 + level.random.nextDouble() * 0.02,
                    (level.random.nextDouble() - 0.5) * 0.01);
        }
    }

    public void setChangedAndSync() {
        setChanged();
        if (level instanceof ServerLevel server) {
            BlockState s = getBlockState();
            // Reached from onRemove while the position already holds the new
            // state. Writing the hookah back here would resurrect the block the
            // player just picked up, so bail out once it is gone.
            if (isRemoved() || !server.getBlockState(worldPosition).is(s.getBlock())) return;
            boolean hasCoal = !items.get(SLOT_COAL).isEmpty();
            if (s.hasProperty(HookahBlock.HAS_COAL)
                    && s.getValue(HookahBlock.HAS_COAL) != hasCoal) {
                server.setBlock(worldPosition, s.setValue(HookahBlock.HAS_COAL, hasCoal), 3);
            } else {
                server.sendBlockUpdated(worldPosition, s, s, 3);
            }
            if (activePlayerUuid != null) {
                ServerPlayer active = server.getServer().getPlayerList().getPlayer(activePlayerUuid);
                if (active != null) {
                    PacketDistributor.sendToPlayer(active, new HookahSyncPayload(worldPosition, activePlayerUuid));
                }
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, lookup);
        activePlayerUuid = null;
        progress = (tag.contains("HookahProgress") ? HookahProgress.read(tag.getCompound("HookahProgress"))
                : new HookahProgress(tag.getInt("SmokeTimer"), tag.getInt("WaterTimer")))
                .bind(items.get(SLOT_TOBACCO), items.get(SLOT_WATER));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        ContainerHelper.saveAllItems(tag, items, lookup);
        tag.putInt("SmokeTimer", progress.smokePuffs());
        tag.putInt("WaterTimer", progress.waterPuffs());
        tag.put("HookahProgress", progress.update(CustomData.EMPTY).copyTag());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        CompoundTag tag = super.getUpdateTag(lookup);
        ContainerHelper.saveAllItems(tag, items, lookup);
        if (activePlayerUuid != null) tag.putUUID("ActivePlayer", activePlayerUuid);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        super.handleUpdateTag(tag, lookup);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, lookup);
        activePlayerUuid = tag.hasUUID("ActivePlayer") ? tag.getUUID("ActivePlayer") : null;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookup) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) handleUpdateTag(tag, lookup);
    }

    public static final class HookahContainer implements Container {
        private final NonNullList<ItemStack> backing;
        private final Runnable onChange;
        private final HookahBlockEntity be;

        public HookahContainer(NonNullList<ItemStack> backing, Runnable onChange, HookahBlockEntity be) {
            this.backing = backing;
            this.onChange = onChange;
            this.be = be;
        }

        @Override public int getContainerSize() { return backing.size(); }
        @Override public boolean isEmpty() { return backing.stream().allMatch(ItemStack::isEmpty); }
        @Override public ItemStack getItem(int slot) { return backing.get(slot); }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack s = ContainerHelper.removeItem(backing, slot, amount);
            if (!s.isEmpty()) onChange.run();
            return s;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack s = ContainerHelper.takeItem(backing, slot);
            if (!s.isEmpty()) onChange.run();
            return s;
        }

        @Override public void setItem(int slot, ItemStack stack) { backing.set(slot, stack); onChange.run(); }
        @Override public void setChanged() { onChange.run(); }
        @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(be, player); }
        @Override public void clearContent() { backing.clear(); onChange.run(); }
    }
}
