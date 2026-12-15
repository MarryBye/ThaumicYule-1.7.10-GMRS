package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

public class BlockYuleMailbox extends BlockContainer {

    private IIcon icon;

    public BlockYuleMailbox() {
        super(Material.wood);
        setBlockName("yule_mailbox");
        setHardness(1.5F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        // Matches the baked mailbox model bounds (scaled into one block): x 3.57..12.43, y 0..15.80, z 4..12.
        setBlockBounds(0.2231F, 0.0F, 0.25F, 0.7769F, 0.9875F, 0.75F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("thaumicyule:yule_mailbox");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleMailbox();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            world.addBlockEvent(x, y, z, this, YuleAnim.MAILBOX_OPEN, 0);
            YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.MAILBOX_OPEN, 0.85F, 1.0F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_MAILBOX, world, x, y, z);
        }
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleMailbox) {
                ((TileEntityYuleMailbox) tile).triggerAnimation(eventId, eventParam);
            }
            return true;
        }
        return false;
    }
}
