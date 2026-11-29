/*
 * This file is part of Applied Energistics 2. Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved. Applied
 * Energistics 2 is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General
 * Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any
 * later version. Applied Energistics 2 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General
 * Public License for more details. You should have received a copy of the GNU Lesser General Public License along with
 * Applied Energistics 2. If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.core.sync.packets;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.container.AEBaseContainer;
import appeng.container.PrimaryGui;
import appeng.container.implementations.ContainerAdvancedInscriber;
import appeng.container.implementations.ContainerCellWorkbench;
import appeng.container.implementations.ContainerCraftConfirm;
import appeng.container.implementations.ContainerCraftingCPU;
import appeng.container.implementations.ContainerCraftingDiagnosticTerminal;
import appeng.container.implementations.ContainerInterface;
import appeng.container.implementations.ContainerNetworkStatus;
import appeng.container.implementations.ContainerNetworkTool;
import appeng.container.implementations.ContainerOreFilter;
import appeng.container.implementations.ContainerPriority;
import appeng.container.implementations.ContainerQuartzKnife;
import appeng.container.implementations.ContainerRenamer;
import appeng.container.implementations.ContainerSecurity;
import appeng.container.implementations.ContainerStorageBus;
import appeng.container.implementations.ContainerStorageReshuffle;
import appeng.container.interfaces.ICraftingCPUSelectorContainer;
import appeng.core.sync.AppEngPacket;
import appeng.core.sync.network.INetworkInfo;
import appeng.helpers.IMouseWheelItem;
import appeng.items.tools.ToolMemoryCard;
import appeng.tile.networking.TileController;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class PacketValueConfig extends AppEngPacket {

    public static final String CONTROLLER_ANIMATION_DEFAULT = "ControllerAnimationDefault";
    public static final String MEMORY_CARD_COPY_PATTERNS = "MemoryCardCopyPatterns";
    public static final String APPLY_CONTROLLER_ANIMATION_DEFAULT = "ApplyControllerAnimationDefault";
    public static final String CYCLE_CONTROLLER_ANIMATION = "CycleControllerAnimation";
    public static final String CYCLE_CONTROLLER_ANIMATION_BACKWARDS = "CycleControllerAnimationBackwards";

    private final String Name;
    private final String Value;

    // automatic.
    public PacketValueConfig(final ByteBuf stream) throws IOException {
        final DataInputStream dis = new DataInputStream(
                new ByteArrayInputStream(stream.array(), stream.readerIndex(), stream.readableBytes()));
        this.Name = dis.readUTF();
        this.Value = dis.readUTF();
        // dis.close();
    }

    // api
    public PacketValueConfig(final String name, final String value) throws IOException {
        this.Name = name;
        this.Value = value;

        final ByteBuf data = Unpooled.buffer();

        data.writeInt(this.getPacketID());

        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        final DataOutputStream dos = new DataOutputStream(bos);
        dos.writeUTF(name);
        dos.writeUTF(value);
        // dos.close();

        data.writeBytes(bos.toByteArray());

        this.configureWrite(data);
    }

    @Override
    public void serverPacketData(final INetworkInfo manager, final AppEngPacket packet, final EntityPlayer player) {
        final Container c = player.openContainer;

        if (this.Name.equals(CONTROLLER_ANIMATION_DEFAULT)) {
            TileController.setPlayerDefaultAnimation(player, this.Value);
        } else if (this.Name.equals(MEMORY_CARD_COPY_PATTERNS)) {
            ToolMemoryCard.setCopyPatterns(player, Boolean.parseBoolean(this.Value));
        } else if (this.Name.equals("Item") && player.getHeldItem() != null
                && player.getHeldItem().getItem() instanceof IMouseWheelItem) {
            final ItemStack is = player.getHeldItem();
            final IMouseWheelItem si = (IMouseWheelItem) is.getItem();
            si.onWheel(player, is, this.Value.equals("WheelUp"));
        } else if (this.Name.equals("CPUTable.Cpu.Set") && c instanceof final ICraftingCPUSelectorContainer qk) {
            qk.selectCPU(Integer.parseInt(this.Value));
        } else if (this.Name.equals("CPUTable.Cpu.Priority") && c instanceof final ICraftingCPUSelectorContainer qk) {
            // value is "<cpuSerial>:<delta>".
            final String[] parts = this.Value.split(":", 2);
            if (parts.length == 2) {
                try {
                    qk.adjustCpuPriority(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                } catch (final NumberFormatException ignored) {
                    // malformed
                }
            }
        } else if (this.Name.equals("Terminal.StartWithFollow") && c instanceof final ContainerCraftConfirm qk) {
            qk.startJob(true);
        } else if (this.Name.equals("Terminal.Start") && c instanceof final ContainerCraftConfirm qk) {
            qk.startJob();
        } else if (this.Name.equals("Terminal.OptimizePatterns") && c instanceof final ContainerCraftConfirm qk) {
            qk.optimizePatterns();
        } else if (this.Name.startsWith("Reshuffle.") && c instanceof final ContainerStorageReshuffle qk) {
            switch (this.Name) {
                case "Reshuffle.TypeFilter" -> qk.toggleTypeFilter(this.Value);
                case "Reshuffle.Start" -> qk.startReshuffle();
                case "Reshuffle.Cancel" -> qk.cancelReshuffle();
                case "Reshuffle.Scan" -> qk.performNetworkScan();
                case "Reshuffle.View" -> qk.setView(this.Value);
            }
        } else if (this.Name.equals("AdvancedInscriber.Lock") && c instanceof final ContainerAdvancedInscriber qk) {
            final String[] parts = this.Value.split(":", 2);
            if (parts.length == 2) {
                qk.setLock(parts[0], Boolean.parseBoolean(parts[1]));
            }
        } else if (this.Name.equals("Interface.DoublePatterns") && c instanceof final ContainerInterface qk) {
            qk.doublePatterns(Integer.parseInt(this.Value));
        } else if (this.Name.startsWith("TileCrafting.") && c instanceof final ContainerCraftingCPU qk) {
            switch (this.Name) {
                case "TileCrafting.Cancel" -> qk.cancelCrafting();
                case "TileCrafting.Suspend" -> qk.suspendCrafting();
                case "TileCrafting.Follow" -> qk.togglePlayerFollowStatus(this.Value);
                case "TileCrafting.Allow" -> qk.changeAllowMode(this.Value);
            }
        } else if (this.Name.equals("CraftingDiagnostics.Search")
                && c instanceof final ContainerCraftingDiagnosticTerminal qk) {
            qk.setSearchText(this.Value);
        } else if (this.Name.equals("QuartzKnife.Name") && c instanceof final ContainerQuartzKnife qk) {
            qk.setName(this.Value);
        } else if (this.Name.equals("QuartzKnife.ReName") && c instanceof final ContainerRenamer qk) {
            qk.setNewName(this.Value);
            final PrimaryGui pGui = qk.getPrimaryGui();
            if (pGui != null) {
                pGui.open(player);
            } else {
                player.closeScreen();
            }
        } else if (this.Name.equals("TileSecurity.ToggleOption") && c instanceof ContainerSecurity sc) {
            sc.toggleSetting(this.Value, player);
        } else if (this.Name.equals("PriorityHost.Priority") && c instanceof ContainerPriority pc) {
            pc.setPriority(Integer.parseInt(this.Value), player);
        } else if (this.Name.equals("OreFilter") && c instanceof ContainerOreFilter fc) {
            fc.setFilter(this.Value);
        } else if (this.Name.startsWith("StorageBus.") && c instanceof final ContainerStorageBus ccw) {
            if (this.Name.equals("StorageBus.Action")) {
                switch (this.Value) {
                    case "Partition" -> ccw.partition(false);
                    case "Partition-Clear" -> ccw.partition(true);
                    case "Clear" -> ccw.clear();
                }
            }
        } else if (this.Name.startsWith("CellWorkbench.") && c instanceof final ContainerCellWorkbench ccw) {
            if (this.Name.equals("CellWorkbench.Fuzzy")) {
                ccw.setFuzzy(FuzzyMode.valueOf(this.Value));
            }
        } else if (this.Name.equals("NetworkStatus") && c instanceof final ContainerNetworkStatus qk) {
            if (this.Value.equals("ToggleDiagnostics")) {
                qk.toggleDiagnosticsMode();
            } else if (this.Value.equals("ToggleFlowTracking")) {
                qk.toggleFlowTrackingMode();
            } else if (this.Value.equals("OpenReshuffle")) {
                qk.openReshuffle(player);
            } else if (this.Value.equals("ToggleLiteCrafting")) {
                qk.toggleLiteCraftingMode();
            } else if (this.Value.equals(APPLY_CONTROLLER_ANIMATION_DEFAULT)) {
                qk.setControllerAnimation(TileController.getPlayerDefaultAnimation(player));
            } else if (this.Value.equals(CYCLE_CONTROLLER_ANIMATION)) {
                qk.cycleControllerAnimation(false);
            } else if (this.Value.equals(CYCLE_CONTROLLER_ANIMATION_BACKWARDS)) {
                qk.cycleControllerAnimation(true);
            }
        } else if (c instanceof ContainerNetworkTool) {
            if (this.Name.equals("NetworkTool")) {
                if (this.Value.equals("Toggle")) {
                    ((ContainerNetworkTool) c).toggleFacadeMode();
                }
            }
        } else if (c instanceof IConfigurableObject) {
            final IConfigManager cm = ((IConfigurableObject) c).getConfigManager();

            for (final Settings e : cm.getSettings()) {
                if (e.name().equals(this.Name)) {
                    final Enum<?> def = cm.getSetting(e);

                    try {
                        cm.putSetting(e, Enum.valueOf(def.getClass(), this.Value));
                    } catch (final IllegalArgumentException err) {
                        // :P
                    }

                    break;
                }
            }
        }
    }

    @Override
    public void clientPacketData(final INetworkInfo network, final AppEngPacket packet, final EntityPlayer player) {
        final Container c = player.openContainer;

        if (this.Name.equals("CustomName") && c instanceof AEBaseContainer) {
            ((AEBaseContainer) c).setCustomName(this.Value);
        } else if (c instanceof IConfigurableObject) {
            final IConfigManager cm = ((IConfigurableObject) c).getConfigManager();

            for (final Settings e : cm.getSettings()) {
                if (e.name().equals(this.Name)) {
                    final Enum<?> def = cm.getSetting(e);

                    try {
                        cm.putSetting(e, Enum.valueOf(def.getClass(), this.Value));
                    } catch (final IllegalArgumentException err) {
                        // :P
                    }

                    break;
                }
            }
        }
    }

}
