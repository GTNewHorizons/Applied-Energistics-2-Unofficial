package appeng.items.tools;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.item.ItemStackNBT;

import appeng.api.config.AdvancedWirelessToolMode;
import appeng.api.config.Settings;
import appeng.api.config.WirelessToolGroupBy;
import appeng.api.config.WirelessToolMode;
import appeng.api.config.YesNo;
import appeng.api.implementations.guiobjects.IGuiItem;
import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.api.networking.IGridHost;
import appeng.api.util.IConfigManager;
import appeng.core.features.AEFeature;
import appeng.core.localization.WirelessMessages;
import appeng.core.sync.GuiBridge;
import appeng.helpers.IWirelessLink;
import appeng.helpers.WireLessToolHelper;
import appeng.helpers.WirelessAnchor;
import appeng.items.AEBaseItem;
import appeng.items.contents.WirelessKitObject;
import appeng.server.ServerHelper;
import appeng.util.ConfigManager;
import appeng.util.Platform;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ToolWirelessKit extends AEBaseItem implements IGuiItem {

    public ToolWirelessKit() {
        this.setFeature(EnumSet.of(AEFeature.Core));
        this.setMaxStackSize(1);
    }

    @Override
    public void onUpdate(ItemStack is, World w, Entity e, int p_77663_4_, boolean p_77663_5_) {
        if (!is.hasTagCompound()) WireLessToolHelper.newNBT(is);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack is, World w, EntityPlayer p) {
        if (Platform.isClient()) {
            return is;
        }

        final IConfigManager cm = getConfigManager(is);
        if (ServerHelper.WIRELESS_MODE_SWITCH.isKeyDown(p)) {
            WireLessToolHelper.nextToolMode(p, cm);
            return is;
        }

        final WirelessToolMode mode = WireLessToolHelper.getMode(is);
        if (p.isSneaking() && ServerHelper.WIRELESS_EXTRA_ACTION.isKeyDown(p)) {
            WireLessToolHelper.clearNBT(is, mode, p);
            return is;
        }

        if (p.isSneaking() && (mode == WirelessToolMode.Advanced || mode == WirelessToolMode.AdvancedLine)) {
            WireLessToolHelper.nextConnectMode(cm, p);
            return is;
        }

        if (mode == WirelessToolMode.Super) {
            Platform.openGUI(p, null, ForgeDirection.UNKNOWN, GuiBridge.GUI_SUPER_WIRELESS_KIT);
            return is;
        }

        return is;
    }

    @Override
    public boolean onItemUse(ItemStack is, EntityPlayer p, World w, int x, int y, int z, int side, float xOff,
            float yOff, float zOff) {
        if (Platform.isClient()) return true;

        final WirelessToolMode mode = (WirelessToolMode) getConfigManager(is).getSetting(Settings.WIRELESS_TOOL_MODE);
        final TileEntity te = w.getTileEntity(x, y, z);

        if (mode == WirelessToolMode.Super && te instanceof IGridHost)
            return WireLessToolHelper.bindSuper(te, is, w, p, xOff, yOff, zOff);

        final IWirelessLink target = WireLessToolHelper.resolveClicked(te, xOff, yOff, zOff);
        if (target == null) return false;

        return switch (mode) {
            case Simple -> WireLessToolHelper.bindSimple(target, is, w, p);
            case Advanced -> WireLessToolHelper.bindAdvanced(target, is, w, p, false);
            case AdvancedLine -> WireLessToolHelper.bindAdvanced(target, is, w, p, true);
            default -> false;
        };
    }

    public static IConfigManager getConfigManager(final ItemStack target) {
        final ConfigManager out = new ConfigManager((manager, settingName, newValue) -> {
            final NBTTagCompound data = ItemStackNBT.get(target);
            manager.writeToNBT(data);
        });

        out.registerSetting(Settings.WIRELESS_TOOL_MODE, WirelessToolMode.Simple);
        out.registerSetting(Settings.WIRELESS_TOOL_GROUP_BY, WirelessToolGroupBy.Single);
        out.registerSetting(Settings.WIRELESS_TOOL_HIDE_BOUNDED, YesNo.NO);
        out.registerSetting(Settings.ADVANCED_WIRELESS_TOOL_MODE, AdvancedWirelessToolMode.Queueing);

        out.readFromNBT((NBTTagCompound) ItemStackNBT.get(target).copy());
        return out;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected void addCheckedInformation(ItemStack is, EntityPlayer player, final List<String> lines,
            boolean displayMoreInfo) {
        final IConfigManager cm = getConfigManager(is);
        final WirelessToolMode currentMode = (WirelessToolMode) cm.getSetting(Settings.WIRELESS_TOOL_MODE);
        final String modeSwitchKey = GameSettings.getKeyDisplayString(ServerHelper.WIRELESS_MODE_SWITCH.getKeyCode());
        final String extraActionKey = GameSettings.getKeyDisplayString(ServerHelper.WIRELESS_EXTRA_ACTION.getKeyCode());
        final String sneakKey = GameSettings
                .getKeyDisplayString(Minecraft.getMinecraft().gameSettings.keyBindSneak.getKeyCode());

        lines.add(WirelessMessages.Mode.getLocal(currentMode.getLocal()));
        lines.add(WirelessMessages.ModeToggle.getLocal(modeSwitchKey));
        lines.add(WirelessMessages.SuperClear.getLocal(sneakKey, extraActionKey));

        final NBTTagCompound tag = ItemStackNBT.get(is);

        switch (currentMode) {
            case Simple -> {
                if (tag.getCompoundTag(WireLessToolHelper.NbtSimple).hasNoTags()) {
                    lines.add(WirelessMessages.SimpleEmpty.getLocal());
                } else {
                    final WirelessAnchor anchor = WirelessAnchor
                            .readFromNBT(tag.getCompoundTag(WireLessToolHelper.NbtSimple));
                    lines.add(WirelessMessages.SimpleBounded.getLocal(anchor.getGuiTextShortNoDim()));
                    lines.add(WirelessMessages.SimpleBound.getLocal());
                }
            }

            case Advanced, AdvancedLine -> {
                final AdvancedWirelessToolMode mode = (AdvancedWirelessToolMode) cm
                        .getSetting(Settings.ADVANCED_WIRELESS_TOOL_MODE);
                lines.add(WirelessMessages.AdvancedActivated.getLocal(mode.getLocal()));

                if (currentMode == WirelessToolMode.Advanced) {
                    final List<WirelessAnchor> dcl = WirelessAnchor
                            .readAsListFromNBT(tag.getCompoundTag(WireLessToolHelper.NbtAdvanced));
                    if (dcl.isEmpty()) {
                        if (mode == AdvancedWirelessToolMode.Queueing)
                            lines.add(WirelessMessages.AdvancedQueueEmpty.getLocal());
                        else lines.add(WirelessMessages.AdvancedBindingEmpty.getLocal());
                    } else {
                        if (GuiScreen.isShiftKeyDown()) {
                            if (mode == AdvancedWirelessToolMode.Queueing)
                                lines.add(WirelessMessages.AdvancedQueueNotEmpty.getLocal());
                            else lines.add(WirelessMessages.AdvancedBindingNotEmpty.getLocal());
                            dcl.forEach(dc -> lines.add(dc.getGuiTextShort()));
                            return;
                        } else lines.add(WirelessMessages.AdvancedNext.getLocal(dcl.get(0).getGuiTextShortNoDim()));
                    }

                    if (mode == AdvancedWirelessToolMode.Queueing)
                        lines.add(WirelessMessages.AdvancedQueueingHubQol.getLocal(extraActionKey));
                    else lines.add(WirelessMessages.AdvancedBindingHubQol.getLocal(extraActionKey));
                } else {
                    final NBTTagCompound line;
                    if (mode == AdvancedWirelessToolMode.Queueing)
                        line = tag.getCompoundTag(WireLessToolHelper.NbtAdvancedLineQueue);
                    else line = tag.getCompoundTag(WireLessToolHelper.NbtAdvancedLineBinding);

                    if (!line.hasKey(WireLessToolHelper.NbtAdvanced1StPoint))
                        lines.add(WirelessMessages.AdvancedLineEmpty1st.getLocal());
                    else {
                        lines.add(
                                WirelessMessages.AdvancedLine1st.getLocal(
                                        WirelessAnchor
                                                .readFromNBT(
                                                        line.getCompoundTag(WireLessToolHelper.NbtAdvanced1StPoint))
                                                .getGuiTextShort()));

                        if (!line.hasKey(WireLessToolHelper.NbtAdvanced2ndPoint))
                            lines.add(WirelessMessages.AdvancedLineEmpty2nd.getLocal());
                        else {
                            lines.add(
                                    WirelessMessages.AdvancedLine2nd.getLocal(
                                            WirelessAnchor
                                                    .readFromNBT(
                                                            line.getCompoundTag(WireLessToolHelper.NbtAdvanced2ndPoint))
                                                    .getGuiTextShort()));
                            lines.add(WirelessMessages.AdvancedQueueingLineNotEmpty.getLocal());
                        }
                    }
                }

                lines.add(WirelessMessages.AdvancedHowToggle.getLocal(sneakKey));
            }

            case Super -> {
                final NBTTagCompound stash = tag.getCompoundTag(WireLessToolHelper.NbtSuper);
                final List<WirelessAnchor> dcl = WirelessAnchor
                        .readAsListFromNBT(stash.getCompoundTag(WireLessToolHelper.NbtSuperPos));
                if (dcl.isEmpty()) lines.add(WirelessMessages.SuperNetworkListEmpty.getLocal());
                else {
                    lines.add(WirelessMessages.SuperNetworkList.getLocal());
                    final NBTTagList tagNames = stash.getTagList(WireLessToolHelper.NbtSuperNames, NBT.TAG_COMPOUND);
                    for (final WirelessAnchor network : dcl) {
                        String customName = "";

                        // the position sits under "network", and colour entries carry a colour name instead
                        for (int i = 0; i < tagNames.tagCount(); i++) {
                            final NBTTagCompound tagName = tagNames.getCompoundTagAt(i);
                            if (!tagName.hasKey("networkName")) continue;
                            if (!network.equals(WirelessAnchor.readFromNBT(tagName.getCompoundTag("network"))))
                                continue;

                            customName = tagName.getString("networkName");
                            break;
                        }

                        lines.add(
                                WirelessMessages.SuperNetwork
                                        .getLocal(customName + " ", network.getGuiTextShortNoDim()));
                    }
                }
            }
        }
    }

    @Override
    public IGuiItemObject getGuiObject(ItemStack is, World world, EntityPlayer player, int x, int y, int z) {
        return new WirelessKitObject(is, world);
    }
}
