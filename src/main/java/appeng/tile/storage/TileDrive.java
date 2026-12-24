/*
 * This file is part of Applied Energistics 2. Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved. Applied
 * Energistics 2 is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General
 * Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any
 * later version. Applied Energistics 2 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General
 * Public License for more details. You should have received a copy of the GNU Lesser General Public License along with
 * Applied Energistics 2. If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.tile.storage;

import static appeng.util.item.AEItemStackType.ITEM_STACK_TYPE;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.google.common.base.Optional;

import appeng.api.AEApi;
import appeng.api.config.AccessRestriction;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.implementations.tiles.IChestOrDrive;
import appeng.api.implementations.tiles.IColorableTile;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.events.MENetworkCellArrayUpdate;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.networking.security.MachineSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.ICellCacheRegistry;
import appeng.api.storage.ICellHandler;
import appeng.api.storage.ICellInventory;
import appeng.api.storage.ICellInventoryHandler;
import appeng.api.storage.ICellWorkbenchItem;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.ISaveProvider;
import appeng.api.storage.data.AEStackTypeRegistry;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import appeng.api.util.DimensionalCoord;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.helpers.IPrimaryGuiIconProvider;
import appeng.helpers.IPriorityHost;
import appeng.items.AEBaseCell;
import appeng.items.materials.ItemMultiMaterial;
import appeng.items.storage.ItemBasicStorageCell;
import appeng.me.GridAccessException;
import appeng.me.storage.MEInventoryHandler;
import appeng.tile.TileEvent;
import appeng.tile.events.TileEventType;
import appeng.tile.grid.AENetworkInvTile;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.tile.inventory.InvOperation;
import appeng.util.ConfigManager;
import appeng.util.IConfigManagerHost;
import appeng.util.IterationCounter;
import appeng.util.Platform;
import io.netty.buffer.ByteBuf;

public class TileDrive extends AENetworkInvTile implements IChestOrDrive, IPriorityHost, IGridTickable, IColorableTile,
        IPrimaryGuiIconProvider, IConfigurableObject, IConfigManagerHost {

    private static final int INV_SIZE = 10;
    /**
     * Masks the part of {@link #state} that contains information
     */
    private static final int STATE_MASK = 0b1111111111111111111111111111111;
    private static final int STATE_ACTIVE_MASK = 1 << 30;

    private final int[] sides = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
    private final AppEngInternalInventory inv = new AppEngInternalInventory(this, INV_SIZE);
    private final ItemStack[] storageTypes = new ItemStack[INV_SIZE];
    private final ICellHandler[] handlersBySlot = new ICellHandler[INV_SIZE];
    private final MEInventoryHandler<IAEItemStack>[] invBySlot = new MEInventoryHandler[INV_SIZE];
    private final BaseActionSource mySrc;
    private final IConfigManager config = new ConfigManager(this);
    private boolean isCached = false;
    @SuppressWarnings("rawtypes")
    private final Map<IAEStackType<?>, List<IMEInventoryHandler>> cellsMap = new IdentityHashMap<>();
    private AEColor paintedColor = AEColor.Transparent;
    /**
     * Bit mask representing the state of all cells and the active status of the drive. The lower 20 bits represent the
     * state of the cells, with each cell state taking up 2 bits. The 21st bit represents the active status of the
     * drive.
     */
    private int state = 0;
    private int type = 0;
    private int priority = 0;
    private boolean wasActive = false;

    public TileDrive() {
        this.mySrc = new MachineSource(this);
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.config.registerSetting(Settings.RESHUFFLE_ACCESS, AccessRestriction.READ_WRITE);
    }

    @TileEvent(TileEventType.NETWORK_WRITE)
    public void writeToStream_TileDrive(final ByteBuf data) {
        data.writeInt(this.state);
        data.writeInt(this.type);
        data.writeByte(this.paintedColor.ordinal());

        for (int slot = 0; slot < INV_SIZE; slot++) {
            final ItemStack cell = this.inv.getStackInSlot(slot);
            data.writeInt(
                    cell == null ? 0
                            : (cell.getItemDamage() << Platform.DEF_OFFSET) | Item.getIdFromItem(cell.getItem()));
        }
    }

    @Override
    public int getCellCount() {
        return INV_SIZE;
    }

    @Override
    public int getCellStatus(final int slot) {
        if (Platform.isClient()) {
            return (this.state >> (slot * 3)) & 0b111;
        }

        final ItemStack cell = this.inv.getStackInSlot(slot);
        final ICellHandler ch = this.handlersBySlot[slot];

        final MEInventoryHandler<IAEItemStack> handler = this.invBySlot[slot];
        if (handler == null) {
            return 0;
        }

        if (ch != null) {
            return ch.getStatusForCell(cell, handler.getInternal());
        }

        return 0;
    }

    @Override
    public int getCellType(final int slot) {
        if (Platform.isClient()) {
            return (this.type >> (slot * 2)) & 0b11;
        }

        final MEInventoryHandler<IAEItemStack> handler = this.invBySlot[slot];
        if (handler == null) {
            return 0;
        }
        if (handler.getInternal() instanceof ICellCacheRegistry iccr) {
            switch (iccr.getCellType()) {
                case ITEM:
                    return 0;
                case FLUID:
                    return 1;
                case ESSENTIA:
                    return 2;
            }
        }
        return 0;
    }

    public MEInventoryHandler<IAEItemStack> getCellInvBySlot(final int slot) {
        return this.invBySlot[slot];
    }

    public ItemStack[] getStorageTypes() {
        return this.storageTypes;
    }

    @Nullable
    public ItemStack getPoweredStorageType(final int slot) {
        return this.isPowered() ? this.storageTypes[slot] : null;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(15, 15, false, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        this.recalculateDisplay();
        return TickRateModulation.SAME;
    }

    @Override
    public boolean isPowered() {
        if (Platform.isClient()) {
            return (this.state & STATE_ACTIVE_MASK) == STATE_ACTIVE_MASK;
        }

        return this.getProxy().isActive();
    }

    @TileEvent(TileEventType.NETWORK_READ)
    public boolean readFromStream_TileDrive(final ByteBuf data) {
        final int oldState = this.state;
        final int oldType = this.type;
        this.state = data.readInt() & STATE_MASK;
        this.type = data.readInt();
        final AEColor oldPaintedColor = this.paintedColor;
        this.paintedColor = AEColor.fromOrdinal(data.readByte());
        this.getProxy().setColor(this.paintedColor);

        boolean changed = oldPaintedColor != this.paintedColor || this.state != oldState || this.type != oldType;
        for (int slot = 0; slot < INV_SIZE; slot++) {
            final int cell = data.readInt();
            final ItemStack oldCell = this.storageTypes[slot];
            final int oldCellId = oldCell == null ? 0
                    : (oldCell.getItemDamage() << Platform.DEF_OFFSET) | Item.getIdFromItem(oldCell.getItem());
            if (cell != oldCellId) {
                this.storageTypes[slot] = cell == 0 ? null
                        : new ItemStack(Item.getItemById(cell & 0xffff), 1, cell >> Platform.DEF_OFFSET);
                changed = true;
            }
        }
        return changed;
    }

    @TileEvent(TileEventType.WORLD_NBT_READ)
    public void readFromNBT_TileDrive(final NBTTagCompound data) {
        this.isCached = false;
        this.config.readFromNBT(data);
        this.priority = data.getInteger("priority");
        if (data.hasKey("paintedColor")) {
            this.paintedColor = AEColor.fromOrdinal(data.getByte("paintedColor"));
            this.getProxy().setColor(this.paintedColor);
        }
    }

    @TileEvent(TileEventType.WORLD_NBT_WRITE)
    public void writeToNBT_TileDrive(final NBTTagCompound data) {
        this.config.writeToNBT(data);
        data.setInteger("priority", this.priority);
        data.setByte("paintedColor", (byte) this.paintedColor.ordinal());
    }

    @MENetworkEventSubscribe
    public void powerRender(final MENetworkPowerStatusChange c) {
        this.recalculateDisplay();
    }

    private void recalculateDisplay() {
        int newState = 0;
        int newType = 0;
        final boolean currentActive = this.getProxy().isActive();
        if (currentActive) {
            newState |= STATE_ACTIVE_MASK;
        }

        if (this.wasActive != currentActive) {
            this.wasActive = currentActive;
            try {
                this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
            } catch (final GridAccessException e) {
                // :P
            }
        }

        for (int x = 0; x < this.getCellCount(); x++) {
            newState |= ((this.getCellStatus(x) & 0b111) << (3 * x));
            newType |= ((this.getCellType(x) & 0b11) << (2 * x));
        }

        if (this.state != newState || this.type != newType) {
            this.markForUpdate();
            this.state = newState;
            this.type = newType;
        }
    }

    @MENetworkEventSubscribe
    public void channelRender(final MENetworkChannelsChanged c) {
        this.recalculateDisplay();
    }

    @Override
    public AECableType getCableConnectionType(final ForgeDirection dir) {
        return AECableType.SMART;
    }

    @Override
    public DimensionalCoord getLocation() {
        return new DimensionalCoord(this);
    }

    @Override
    public IInventory getInternalInventory() {
        return this.inv;
    }

    @Override
    public boolean isItemValidForSlot(final int i, final ItemStack itemstack) {
        return itemstack != null && AEApi.instance().registries().cell().isCellHandled(itemstack);
    }

    @Override
    public void onChangeInventory(final IInventory inv, final int slot, final InvOperation mc, final ItemStack removed,
            final ItemStack added) {
        if (this.isCached) {
            this.isCached = false; // recalculate the storage cell.
            this.updateState();
        }

        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());

            final IStorageGrid gs = this.getProxy().getStorage();
            Platform.postChanges(gs, removed, added, this.mySrc);
        } catch (final GridAccessException ignored) {}

        this.markForUpdate();
    }

    @Override
    public int[] getAccessibleSlotsBySide(final ForgeDirection side) {
        return this.sides;
    }

    private void updateState() {
        if (!this.isCached) {
            this.cellsMap.clear();
            for (IAEStackType<?> type : AEStackTypeRegistry.getAllTypes()) {
                this.cellsMap.put(type, new ArrayList<>());
            }

            double power = 2.0;

            for (int x = 0; x < this.inv.getSizeInventory(); x++) {
                final ItemStack is = this.inv.getStackInSlot(x);
                this.invBySlot[x] = null;
                this.handlersBySlot[x] = null;

                if (is != null) {
                    this.handlersBySlot[x] = AEApi.instance().registries().cell().getHandler(is);

                    if (this.handlersBySlot[x] != null) {
                        for (IAEStackType<?> type : AEStackTypeRegistry.getAllTypes()) {
                            IMEInventoryHandler cell = this.handlersBySlot[x].getCellInventory(is, this, type);
                            if (cell != null) {
                                power += this.handlersBySlot[x].cellIdleDrain(is, cell);

                                final MEInventoryHandler<IAEItemStack> ih = new DriveWatcher<IAEItemStack>(
                                        cell,
                                        cell.getStackType(),
                                        this);
                                ih.setPriority(this.priority);
                                this.invBySlot[x] = ih;
                                this.cellsMap.get(type).add(ih);

                                break;
                            }
                        }
                    }
                }
            }

            this.getProxy().setIdlePowerUsage(power);

            this.isCached = true;
        }
    }

    /// For compatibility with EquivalentEnergistics
    /// https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial/issues/1225
    private static class DriveWatcher<T extends IAEStack<T>> extends MEInventoryHandler<T> {

        private final TileDrive drive;

        public DriveWatcher(final IMEInventory<T> i, final IAEStackType<T> type, final TileDrive drive) {
            super(i, type);
            this.drive = drive;
        }

        @Override
        public AccessRestriction getReshuffleAccess() {
            // A replaced handler still points at a cell that has left the drive
            if (this.drive.isInvalid() || !this.drive.cellsMap.get(this.getStackType()).contains(this)) {
                return AccessRestriction.NO_ACCESS;
            }
            return this.drive.getReshuffleAccess();
        }
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateState();
    }

    @Override
    @Nonnull
    @SuppressWarnings("rawtypes")
    public List<IMEInventoryHandler> getCellArray(IAEStackType<?> type) {
        if (this.getProxy().isActive()) {
            this.updateState();
            return this.cellsMap.get(type);
        }
        return Collections.emptyList();
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public void setPriority(final int newValue) {
        this.priority = newValue;
        this.markDirty();

        this.isCached = false; // recalculate the storage cell.
        this.updateState();

        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
        } catch (final GridAccessException e) {
            // :P
        }
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.config;
    }

    @Override
    public void updateSetting(final IConfigManager manager, final Enum settingName, final Enum newValue) {
        this.markDirty();
    }

    @Override
    public AccessRestriction getReshuffleAccess() {
        return (AccessRestriction) this.config.getSetting(Settings.RESHUFFLE_ACCESS);
    }

    @Override
    public void saveChanges(final IMEInventory cellInventory) {
        this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
    }

    public static void partitionStorageCellToItemsOnCell(ICellInventoryHandler handler) {
        ICellInventory cellInventory = handler.getCellInv();
        if (cellInventory != null) {
            if (cellInventory.getStoredItemTypes() != 0) {
                int idx = 0;
                for (Object partitionStack : handler.getAvailableItems(
                        cellInventory.getStackType().createPrimitiveList(),
                        IterationCounter.fetchNewId())) {
                    final IAEStack<?> aes = ((IAEStack<?>) partitionStack).copy();
                    aes.setStackSize(1);
                    cellInventory.getConfigAEInventory().putAEStackInSlot(idx++, aes);
                }
                cellInventory.getConfigAEInventory().markDirty();
            }
        }
    }

    public static void unpartitionStorageCell(ICellInventoryHandler handler) {
        ICellInventory cellInventory = handler.getCellInv();
        if (cellInventory != null) {
            for (int i = 0; i < cellInventory.getConfigAEInventory().getSizeInventory(); i++) {
                cellInventory.getConfigAEInventory().putAEStackInSlot(i, null);
            }
            cellInventory.getConfigAEInventory().markDirty();
        }
    }

    public static boolean applyStickyCardToItemStorageCell(ICellHandler cellHandler, ItemStack cell, ISaveProvider host,
            ICellWorkbenchItem cellItem) {
        final IMEInventoryHandler<?> inv = cellHandler.getCellInventory(
                cell,
                host,
                cell.getItem() instanceof AEBaseCell abc ? abc.getStackType() : ITEM_STACK_TYPE);
        if (inv instanceof ICellInventoryHandler handler) {
            final ICellInventory cellInventory = handler.getCellInv();
            if (cellInventory != null && cellInventory.getStoredItemTypes() > 0) {
                IInventory cellUpgrades = cellItem.getUpgradesInventory(cell);
                int freeSlot = -1;
                for (int i = 0; i < cellUpgrades.getSizeInventory(); i++) {
                    if (freeSlot == -1 && cellUpgrades.getStackInSlot(i) == null) {
                        freeSlot = i;
                        continue;
                    } else if (cellUpgrades.getStackInSlot(i) == null) {
                        continue;
                    }
                    if (ItemMultiMaterial.instance.getType(cellUpgrades.getStackInSlot(i)) == Upgrades.STICKY) {
                        freeSlot = -1;
                        break;
                    }
                }
                if (freeSlot != -1) {
                    Optional<ItemStack> stickyCard = AEApi.instance().definitions().materials().cardSticky()
                            .maybeStack(1);
                    if (stickyCard.isPresent()) {
                        cellUpgrades.setInventorySlotContents(freeSlot, stickyCard.get());
                        return true;
                    }
                    return false;
                }
            }
        }
        return false;
    }

    @Override
    public boolean toggleItemStorageCellLocking() {
        boolean res = false;
        for (int i = 0; i < this.handlersBySlot.length; i++) {
            ICellHandler cellHandler = this.handlersBySlot[i];
            final ItemStack cell = this.inv.getStackInSlot(i);
            if (ItemBasicStorageCell.checkInvalidForLockingAndStickyCarding(cell, cellHandler)) {
                continue;
            }
            final IMEInventoryHandler<?> inv = cellHandler.getCellInventory(
                    cell,
                    this,
                    cell.getItem() instanceof AEBaseCell abc ? abc.getStackType() : ITEM_STACK_TYPE);
            if (inv instanceof ICellInventoryHandler handler) {
                if (ItemBasicStorageCell.cellIsPartitioned(handler)) {
                    unpartitionStorageCell(handler);
                } else {
                    partitionStorageCellToItemsOnCell(handler);
                }
                res = true;
            }
        }
        if (this.isCached) {
            this.isCached = false;
            this.updateState();
        }
        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
        } catch (final GridAccessException ignored) {}
        return res;
    }

    @Override
    public int applyStickyToItemStorageCells(ItemStack cards) {
        int res = 0;
        for (int i = 0; i < this.handlersBySlot.length; i++) {
            ICellHandler cellHandler = this.handlersBySlot[i];
            ItemStack cell = this.inv.getStackInSlot(i);
            if (ItemBasicStorageCell.checkInvalidForLockingAndStickyCarding(cell, cellHandler)) {
                continue;
            }
            if (cell.getItem() instanceof ICellWorkbenchItem cellItem && res + 1 <= cards.stackSize) {
                if (applyStickyCardToItemStorageCell(cellHandler, cell, this, cellItem)) {
                    res++;
                }
            }
        }
        if (this.isCached) {
            this.isCached = false;
            this.updateState();
        }
        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
        } catch (final GridAccessException ignored) {}
        return res;
    }

    @Override
    public AEColor getColor() {
        return this.paintedColor;
    }

    @Override
    public boolean recolourBlock(ForgeDirection side, AEColor newPaintedColor, EntityPlayer who) {
        if (this.paintedColor == newPaintedColor) {
            return false;
        }
        this.paintedColor = newPaintedColor;
        this.getProxy().setColor(this.paintedColor);
        if (getGridNode(side) != null) {
            getGridNode(side).updateState();
        }
        this.markDirty();
        this.markForUpdate();
        return true;
    }

    @Override
    public ItemStack getPrimaryGuiIcon() {
        return AEApi.instance().definitions().blocks().drive().maybeStack(1).orNull();
    }
}
