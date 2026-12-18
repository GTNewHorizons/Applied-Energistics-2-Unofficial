package appeng.block.misc;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.block.AEBaseTileBlock;
import appeng.core.features.AEFeature;
import appeng.core.localization.PlayerMessages;
import appeng.core.sync.GuiBridge;
import appeng.integration.IntegrationRegistry;
import appeng.integration.IntegrationType;
import appeng.tile.misc.TileCrystalGrowthChamber;
import appeng.util.Platform;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

public class BlockCrystalGrowthChamber extends AEBaseTileBlock {

    @SideOnly(Side.CLIENT)
    private IIcon off;

    public BlockCrystalGrowthChamber() {
        super(Material.iron);
        setTileEntity(TileCrystalGrowthChamber.class);
        setFeature(EnumSet.of(AEFeature.Core));
        setHardness(1);
    }

    @Override
    public boolean onActivated(final World w, final int x, final int y, final int z, final EntityPlayer p,
            final int side, final float hitX, final float hitY, final float hitZ) {
        if (p.isSneaking()) {
            return false;
        }

        final TileCrystalGrowthChamber tg = getTileEntity(w, x, y, z);
        if (tg != null) {
            if (Platform.isServer()) {
                final ItemStack tool = p.getHeldItem();
                if (IntegrationRegistry.INSTANCE.isEnabled(IntegrationType.GT)
                        && GTUtility.isStackInList(tool, GregTechAPI.sScrewdriverList)) {
                    if (p.canPlayerEdit(x, y, z, side, tool) && GTModHandler.damageOrDechargeItem(tool, 1, 200, p)) {
                        final boolean enabled = tg.toggleAutoEject();
                        p.addChatMessage(
                                (enabled ? PlayerMessages.CrystalGrowthAutoEjectEnabled
                                        : PlayerMessages.CrystalGrowthAutoEjectDisabled).toChat());
                        if (tool.stackSize == 0 && p.getHeldItem() == tool) p.destroyCurrentEquippedItem();
                    }
                    return true;
                }
                Platform.openGUI(p, tg, ForgeDirection.getOrientation(side), GuiBridge.GUI_CRYSTAL_GROWTH_CHAMBER);
            }
            return true;
        }
        return false;
    }

    @Override
    public void addInformation(final ItemStack stack, final EntityPlayer player, final List<String> tooltip,
            final boolean advancedItemTooltips) {
        super.addInformation(stack, player, tooltip, advancedItemTooltips);
        if (IntegrationRegistry.INSTANCE.isEnabled(IntegrationType.GT)) {
            tooltip.add(StatCollector.translateToLocal("gui.tooltips.appliedenergistics2.CrystalGrowthAutoEject"));
        }
    }

    public void registerBlockIcons(final IIconRegister ir) {
        super.registerBlockIcons(ir);
        off = ir.registerIcon("appliedenergistics2:CrystalGrowthChamber/main_off");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int direction, int metadata) {
        return blockIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(IBlockAccess w, int x, int y, int z, int s) {
        if (w.getBlockMetadata(x, y, z) == 0) {
            return off;
        }
        return blockIcon;
    }

    @Override
    protected String getTextureName() {
        return "appliedenergistics2:CrystalGrowthChamber/main_on";
    }
}
