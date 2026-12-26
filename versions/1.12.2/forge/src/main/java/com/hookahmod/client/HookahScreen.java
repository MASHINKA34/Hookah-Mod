package com.hookahmod.client;

import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.menu.FilteredSlot;
import com.hookahmod.menu.HookahMenu;
import com.hookahmod.menu.HoseSlot;
import com.hookahmod.network.ToggleMouthpiecePayload;
import net.minecraft.util.text.TextFormatting;
import com.hookahmod.client.legacy.PoseStack;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import com.hookahmod.network.NetworkHandler;


public class HookahScreen extends GuiContainer {
    private final HookahMenu menu;
    private final InventoryPlayer inventory;
    private final ITextComponent title;

    private static final int C_BG         = 0xFF2A1508; // dark mahogany
    private static final int C_BG_GRAIN   = 0xFF1A0C04; // wood grain line
    private static final int C_GOLD_LIGHT = 0xFFDAA520; // top/highlight
    private static final int C_GOLD_MID   = 0xFFB8860B; // side
    private static final int C_GOLD_DARK  = 0xFF6B4A00; // bottom/shadow
    private static final int C_SLOT_INNER = 0xFF0D0808; // slot dark bg
    private static final int C_SEP        = 0xFF6A4A14; // separator line
    private static final int C_STATUS_BG  = 0xFF130A03; // status panel bg
    private static final int C_BTN_BG     = 0xFF7A5808; // brass button bg

    // Y boundary between hookah section and inventory section
    private static final int PANEL_H = 146;

    // Status panel (left of button)
    private static final int STA_X1 = 5,  STA_Y1 = 113, STA_X2 = 91,  STA_Y2 = 143;
    // GuiButton panel (right)
    private static final int BTN_X1 = 95, BTN_Y1 = 113, BTN_X2 = 171, BTN_Y2 = 143;

    // GuiButton widget area (must be inside BTN panel)
    private static final int BUTTON_X    = 97;
    private static final int BUTTON_Y    = 115;
    private static final int BUTTON_W    = 72;
    private static final int BUTTON_H    = 26;
    private static final int BUTTON_TEXT_Y = 123;

    // Status text (inside STA panel)
    private static final int STATUS_X = 9;
    private static final int STATUS_Y = 123;

    // Hose info line
    private static final int HOSE_INFO_Y = 22;

    private GuiButton toggleButton;

    public HookahScreen(HookahMenu menu, InventoryPlayer inv, ITextComponent title) {
        super(menu);
        this.menu = menu;
        this.inventory = inv;
        this.title = title;
        this.xSize  = 176;
        this.ySize = 236;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.toggleButton = new TransparentButton(
                this.guiLeft + BUTTON_X, this.guiTop + BUTTON_Y,
                BUTTON_W, BUTTON_H,
                new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.btn_take"));
        this.addButton(toggleButton);
    }

    private void onToggle() {
        com.hookahmod.HookahMod.LOGGER.debug("Toggling mouthpiece window={} worn={}", menu.windowId, menu.isWearable());
        if (menu.isWearable()) {
            NetworkHandler.sendToServer(ToggleMouthpiecePayload.worn(menu.getWearerUuid()));
        } else {
            NetworkHandler.sendToServer(new ToggleMouthpiecePayload(menu.getPos()));
        }
    }

    private HookahBlockEntity be() { return menu.getBlockEntity(); }

    private boolean isInUseByMe() {
        return menu.isInUseByMe();
    }

    private boolean isBusyByOther() {
        return menu.isInUse() && !isInUseByMe();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ITextComponent label = isInUseByMe()
                ? new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.btn_release")
                : new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.btn_take");
        toggleButton.displayString = label.getFormattedText();
        toggleButton.enabled = !isBusyByOther();
    }

    //  Background - drawn entirely in code, no external texture
    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) { PoseStack gg = new PoseStack();
        int x = this.guiLeft;
        int y = this.guiTop;
        int w = this.xSize;

        net.minecraft.client.gui.Gui.drawRect(x, y, x + w, y + PANEL_H, C_BG);

        // Wood grain horizontal lines
        for (int i = 0; i < 10; i++) {
            net.minecraft.client.gui.Gui.drawRect(x + 4, y + 9 + i * 14, x + w - 4, y + 10 + i * 14, C_BG_GRAIN);
        }

        // Outer 2-px gold border
        net.minecraft.client.gui.Gui.drawRect(x,         y,          x + w,  y + 2,       C_GOLD_LIGHT);
        net.minecraft.client.gui.Gui.drawRect(x,         y + PANEL_H - 2, x + w,  y + PANEL_H, C_GOLD_DARK);
        net.minecraft.client.gui.Gui.drawRect(x,         y + 2,      x + 2,  y + PANEL_H - 2, C_GOLD_MID);
        net.minecraft.client.gui.Gui.drawRect(x + w - 2, y + 2,      x + w,  y + PANEL_H - 2, C_GOLD_MID);

        // Title separator
        net.minecraft.client.gui.Gui.drawRect(x + 4, y + 16, x + w - 4, y + 17, C_SEP);

        // Hose slot (centered, upper area)
        goldSlotFrame(gg, x + HookahMenu.HOSE_SLOT_X, y + HookahMenu.HOSE_SLOT_Y);

        // Separator above consumables
        net.minecraft.client.gui.Gui.drawRect(x + 4, y + 77, x + w - 4, y + 78, C_SEP);

        // Three consumable slots
        goldSlotFrame(gg, x + HookahMenu.TOBACCO_X, y + HookahMenu.CONSUME_ROW_Y);
        goldSlotFrame(gg, x + HookahMenu.COAL_X,    y + HookahMenu.CONSUME_ROW_Y);
        goldSlotFrame(gg, x + HookahMenu.WATER_X,   y + HookahMenu.CONSUME_ROW_Y);

        // Separator above status/button row
        net.minecraft.client.gui.Gui.drawRect(x + 4, y + 110, x + w - 4, y + 111, C_GOLD_MID);

        // Status dark panel
        net.minecraft.client.gui.Gui.drawRect(x + STA_X1, y + STA_Y1, x + STA_X2, y + STA_Y2, C_STATUS_BG);
        borderRect(gg, x + STA_X1, y + STA_Y1, STA_X2 - STA_X1, STA_Y2 - STA_Y1);

        // Brass button panel
        net.minecraft.client.gui.Gui.drawRect(x + BTN_X1, y + BTN_Y1, x + BTN_X2, y + BTN_Y2, C_BTN_BG);
        net.minecraft.client.gui.Gui.drawRect(x + BTN_X1, y + BTN_Y1, x + BTN_X2, y + BTN_Y1 + 2, C_GOLD_LIGHT); // top shine
        net.minecraft.client.gui.Gui.drawRect(x + BTN_X1, y + BTN_Y2 - 2, x + BTN_X2, y + BTN_Y2, 0xFF3A2800);   // bottom shadow
        borderRect(gg, x + BTN_X1, y + BTN_Y1, BTN_X2 - BTN_X1, BTN_Y2 - BTN_Y1);

        int invTop = y + PANEL_H;
        net.minecraft.client.gui.Gui.drawRect(x,     invTop,     x + w, y + ySize, 0xFF1F140A);
        net.minecraft.client.gui.Gui.drawRect(x + 2, invTop + 2, x + w - 2, y + ySize - 2, 0xFF3A2516);
        net.minecraft.client.gui.Gui.drawRect(x + 5, invTop + 5, x + w - 5, y + ySize - 5, 0xFF1F140A);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBg(gg, x + 8 + col * 18, y + HookahMenu.INV_ROW_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBg(gg, x + 8 + col * 18, y + HookahMenu.INV_HOTBAR_Y);
        }
    }

    // 2-px beveled gold border around a rectangle
    private static void borderRect(PoseStack gg, int x, int y, int w, int h) {
        net.minecraft.client.gui.Gui.drawRect(x,         y,         x + w, y + 1,     C_GOLD_LIGHT);
        net.minecraft.client.gui.Gui.drawRect(x,         y + h - 1, x + w, y + h,     C_GOLD_DARK);
        net.minecraft.client.gui.Gui.drawRect(x,         y + 1,     x + 1, y + h - 1, C_GOLD_MID);
        net.minecraft.client.gui.Gui.drawRect(x + w - 1, y + 1,     x + w, y + h - 1, C_GOLD_DARK);
    }

    // Gold-framed slot (frame is 2 px, inner 16×16)
    private static void goldSlotFrame(PoseStack gg, int sx, int sy) {
        net.minecraft.client.gui.Gui.drawRect(sx, sy, sx + 16, sy + 16, C_SLOT_INNER);
        net.minecraft.client.gui.Gui.drawRect(sx - 2, sy - 2, sx + 18, sy - 1,  C_GOLD_LIGHT);
        net.minecraft.client.gui.Gui.drawRect(sx - 2, sy + 17, sx + 18, sy + 18, C_GOLD_DARK);
        net.minecraft.client.gui.Gui.drawRect(sx - 2, sy - 1, sx - 1,  sy + 17,  C_GOLD_MID);
        net.minecraft.client.gui.Gui.drawRect(sx + 17, sy - 1, sx + 18, sy + 17, C_GOLD_DARK);
    }

    // Standard inventory slot background
    private static void drawSlotBg(PoseStack gg, int sx, int sy) {
        net.minecraft.client.gui.Gui.drawRect(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF000000);
        net.minecraft.client.gui.Gui.drawRect(sx, sy, sx + 16, sy + 16, 0xFF5C4A36);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int labelColor = 0xFFE6D6B0;

        int tw = this.fontRenderer.getStringWidth(this.title.getFormattedText());
        this.fontRenderer.drawString(this.title.getFormattedText(), (this.xSize - tw) / 2, 6, labelColor);
        this.fontRenderer.drawString(this.inventory.getDisplayName().getFormattedText(), 8, 150, labelColor);

        // Hose info
        HookahBlockEntity be = be();
        HookahHoseType type = menu.getHoseType();
        ITextComponent hoseLine;
        int hoseColor;
        if (type == HookahHoseType.NONE) {
            hoseLine = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hose_not_installed");
            hoseColor = 0xFFE08080;
        } else if (type == HookahHoseType.SHORT) {
            hoseLine = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hose_short");
            hoseColor = 0xFFC0E080;
        } else {
            hoseLine = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hose_long");
            hoseColor = 0xFFC0E080;
        }
        int hw = this.fontRenderer.getStringWidth(hoseLine.getFormattedText());
        this.fontRenderer.drawString(hoseLine.getFormattedText(), (this.xSize - hw) / 2, HOSE_INFO_Y, hoseColor);

        // Status
        ITextComponent status;
        int statusColor;
        if (isInUseByMe()) {
            status = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.status_yours");
            statusColor = 0xFF7FE07F;
        } else if (isBusyByOther()) {
            status = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.status_busy");
            statusColor = 0xFFE08080;
        } else {
            status = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.status_free");
            statusColor = 0xFF80C0FF;
        }
        this.fontRenderer.drawString(status.getFormattedText(), STATUS_X, STATUS_Y, statusColor);

        // GuiButton label
        String btnText = toggleButton.displayString;
        int btnW = this.fontRenderer.getStringWidth(btnText);
        int btnColor = toggleButton.enabled ? 0xFF1A0A02 : 0xFF5C4A36;
        this.fontRenderer.drawString(btnText, BUTTON_X + (BUTTON_W - btnW) / 2, BUTTON_TEXT_Y, btnColor);

        // "Fill slots" hint
        if (isInUseByMe() && !menu.hasAllConsumables()) {
            ITextComponent hint = new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.fill_slots").setStyle(new net.minecraft.util.text.Style().setItalic(true));
            int hwt = this.fontRenderer.getStringWidth(hint.getFormattedText());
            this.fontRenderer.drawString(hint.getFormattedText(), (this.xSize - hwt) / 2, 150 - 12, 0xFFB0B0B0);
        }
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        super.renderHoveredToolTip(mouseX, mouseY);
        Slot s = this.getSlotUnderMouse();
        if (s == null || s.getHasStack()) return;
        ITextComponent hint = emptySlotHint(s);
        if (hint != null) {
            this.drawHoveringText(hint.getFormattedText(), mouseX, mouseY);
        }
    }

    private static ITextComponent emptySlotHint(Slot s) {
        if (s instanceof HoseSlot) return new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hint_hose");
        if (s instanceof FilteredSlot fs) {
            if (fs.allowedItem() == com.hookahmod.registry.ModItems.HOOKAH_TOBACCO.get())
                return new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hint_tobacco");
            if (fs.allowedItem() == com.hookahmod.registry.ModItems.HOOKAH_CHARCOAL.get())
                return new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hint_coal");
            if (fs.allowedItem() == com.hookahmod.registry.ModItems.HOOKAH_WATER_BOTTLE.get())
                return new net.minecraft.util.text.TextComponentTranslation("gui.hookahmod.hint_water");
        }
        return null;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button == toggleButton && !isBusyByOther()) onToggle();
    }

    private static class TransparentButton extends GuiButton {
        TransparentButton(int x, int y, int w, int h, ITextComponent msg) {
            super(0, x, y, w, h, msg.getFormattedText());
        }

        @Override public void drawButton(net.minecraft.client.Minecraft client, int mouseX, int mouseY, float partialTick) {
            if (mousePressed(client, mouseX, mouseY)) {
                net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, 0x22FFFFFF);
            }
        }
    }
}
