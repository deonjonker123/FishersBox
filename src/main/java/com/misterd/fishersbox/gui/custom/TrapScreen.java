package com.misterd.fishersbox.gui.custom;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.TrapTier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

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

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (isOver(BAR_X, BAR_Y - 2, BAR_W, BAR_H + 4, mouseX, mouseY)) {
            graphics.setComponentTooltipForNextFrame(this.font, statusTooltip(), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    private List<Component> statusTooltip() {
        return switch (this.menu.getStatus()) {
            case RUNNING -> List.of(
                    Component.translatable("tooltip.fishersbox.trap.status.running", this.menu.getProgressPercent()).withStyle(ChatFormatting.GREEN),
                    Component.translatable("tooltip.fishersbox.trap.status.remaining", this.menu.getSecondsRemaining()).withStyle(ChatFormatting.GRAY));
            case NO_LIQUID -> List.of(Component.translatable(this.menu.getTier().worksInLava()
                    ? "tooltip.fishersbox.trap.status.no_liquid_or_lava"
                    : "tooltip.fishersbox.trap.status.no_liquid").withStyle(ChatFormatting.RED));
            case NO_BAIT -> List.of(Component.translatable("tooltip.fishersbox.trap.status.no_bait").withStyle(ChatFormatting.RED));
            case STORAGE_FULL -> List.of(Component.translatable("tooltip.fishersbox.trap.status.storage_full").withStyle(ChatFormatting.RED));
        };
    }

    private boolean isOver(int x, int y, int width, int height, int mouseX, int mouseY) {
        int left = this.leftPos + x;
        int top = this.topPos + y;
        return mouseX >= left && mouseX < left + width && mouseY >= top && mouseY < top + height;
    }
}