package com.misterd.fishersbox.gui.custom;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.TrapTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class TrapScreen extends AbstractContainerScreen<TrapMenu> {
    private static final int GUI_W = 176;
    private static final int BAR_X = 8;
    private static final int BAR_Y = 19;
    private static final int BAR_W = 79;
    private static final int BAR_H = 4;

    private final Identifier texture;

    public TrapScreen(TrapMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, GUI_W, TrapMenu.getImageHeight(menu.getTier()));
        TrapTier tier = menu.getTier();
        this.texture = Identifier.fromNamespaceAndPath(FishersBox.MODID, "textures/gui/" + tier.getSerializedName() + "_trap_gui.png");
        this.inventoryLabelY = TrapMenu.getInventoryY(tier) - 11;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture,
                this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);
        int filled = this.menu.getScaledProgress(BAR_W);
        if (filled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture,
                    this.leftPos + BAR_X, this.topPos + BAR_Y, 0.0F, this.imageHeight,
                    filled, BAR_H, 256, 256);
        }
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }
}