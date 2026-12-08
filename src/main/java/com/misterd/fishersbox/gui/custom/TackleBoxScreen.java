package com.misterd.fishersbox.gui.custom;

import com.misterd.fishersbox.FishersBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class TackleBoxScreen extends AbstractContainerScreen<TackleBoxMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(FishersBox.MODID, "textures/gui/tackle_box_gui.png");
    private static final int GUI_W = 176;
    private static final int GUI_H = 133;
    private static final int HIGHLIGHT_U = 176;
    private static final int HIGHLIGHT_V = 0;
    private static final int HIGHLIGHT_SIZE = 18;
    private static final float COUNT_SCALE = 0.75F;

    public TackleBoxScreen(TackleBoxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, GUI_W, GUI_H);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);
        int selected = this.menu.getContents().selected().ordinal();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                this.leftPos + TackleBoxMenu.BOX_X - 1 + selected * 18, this.topPos + TackleBoxMenu.BOX_Y - 1, HIGHLIGHT_U, HIGHLIGHT_V,
                HIGHLIGHT_SIZE, HIGHLIGHT_SIZE, 256, 256);
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderSlotContents(GuiGraphicsExtractor graphics, ItemStack itemStack, Slot slot, @Nullable String itemCount) {
        if (slot.index >= TackleBoxMenu.BOX_SLOTS) {
            super.renderSlotContents(graphics, itemStack, slot, itemCount);
            return;
        }

        graphics.item(itemStack, slot.x, slot.y, slot.x + slot.y * this.imageWidth);
        if (itemStack.getCount() <= 1) return;

        String text = String.valueOf(itemStack.getCount());
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(COUNT_SCALE, COUNT_SCALE);
        int x = (int) ((slot.x + 17) / COUNT_SCALE) - this.font.width(text);
        int y = (int) ((slot.y + 17) / COUNT_SCALE) - this.font.lineHeight + 1;
        graphics.text(this.font, text, x, y, 0xFFFFFFFF, true);
        pose.popMatrix();
    }
}