package us.kattosaur.changedextras.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import us.kattosaur.changedextras.network.ChangedExtrasNetwork;
import us.kattosaur.changedextras.network.OpenVariantChoicePacket;
import us.kattosaur.changedextras.network.VariantChoicePacket;

import java.util.ArrayList;
import java.util.List;

public class VariantChoiceScreen extends Screen {
    private static final int PANEL_COLOR = 0xF0101010;
    private static final int PANEL_BORDER = 0xFF3A3A3A;
    private static final int TITLE_COLOR = 0xFFE6E6E6;
    private static final int SEPARATOR_COLOR = 0xFF5A5A5A;
    private static final int TEXT_COLOR = 0xFFD8D8D8;
    private static final int MUTED_COLOR = 0xFF9A9A9A;

    private static final int YES_COLOR = 0xFF55D46A;
    private static final int YES_BG = 0xFF1B3A22;
    private static final int YES_BG_HOVER = 0xFF24522F;
    private static final int NO_COLOR = 0xFFE06A6A;
    private static final int NO_BG = 0xFF3A1C1C;
    private static final int NO_BG_HOVER = 0xFF522626;
    private static final int BUTTON_BORDER = 0xFF4A4A4A;

    private static final int OPTION_BG = 0xFF1A1A1A;
    private static final int OPTION_BG_HOVER = 0xFF252525;
    private static final int OPTION_BG_SELECTED = 0xFF243224;
    private static final int OPTION_BORDER_SELECTED = 0xFF55D46A;
    private static final int OPTION_TEXT = 0xFFD8D8D8;
    private static final int OPTION_TEXT_SELECTED = 0xFF7BEA8D;

    private static final int ITEM_BOX_BG = 0xFF141414;
    private static final int ITEM_BOX_BORDER = 0xFF4A4A4A;
    private static final int ITEM_COUNT_COLOR = 0xFFBFE8C5;

    private final List<OpenVariantChoicePacket.Option> options;
    private final List<ItemStack> displayItems = new ArrayList<>();
    private int selectedIndex = 0;
    private boolean answered = false;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private Rect yesButton = Rect.EMPTY;
    private Rect noButton = Rect.EMPTY;
    private Rect[] optionRects = new Rect[0];

    public VariantChoiceScreen(List<OpenVariantChoicePacket.Option> options) {
        super(Component.literal("Variant Choice"));
        this.options = options;
        for (OpenVariantChoicePacket.Option option : options) {
            this.displayItems.add(resolveDisplayItem(option));
        }
    }

    private static ItemStack resolveDisplayItem(OpenVariantChoicePacket.Option option) {
        if (option.items() == null || option.items().isEmpty()) return ItemStack.EMPTY;
        OpenVariantChoicePacket.ItemIcon icon = option.items().get(0);
        ResourceLocation id = ResourceLocation.tryParse(icon.itemId());
        if (id == null) return ItemStack.EMPTY;
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || item == Items.AIR) return ItemStack.EMPTY;
        return new ItemStack(item, Math.max(1, icon.count()));
    }

    @Override
    protected void init() {
        this.panelWidth = Math.min(360, this.width - 40);
        this.panelHeight = computePanelHeight();
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = Math.max(20, (this.height - this.panelHeight) / 2);

        int buttonY = panelY + panelHeight - 30;
        int buttonWidth = 72;
        int buttonHeight = 18;
        int gap = 8;
        int buttonsX = panelX + 14;
        this.yesButton = new Rect(buttonsX, buttonY, buttonWidth, buttonHeight);
        this.noButton = new Rect(buttonsX + buttonWidth + gap, buttonY, buttonWidth, buttonHeight);

        this.optionRects = new Rect[options.size()];
        int listTop = panelY + 72;
        int optionWidth = panelWidth - 28;
        for (int i = 0; i < options.size(); i++) {
            optionRects[i] = new Rect(panelX + 14, listTop + i * 24, optionWidth, 20);
        }
        if (selectedIndex >= options.size()) selectedIndex = 0;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        graphics.fill(panelX - 1, panelY - 1, panelX + panelWidth + 1, panelY + panelHeight + 1, PANEL_BORDER);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, PANEL_COLOR);

        int contentX = panelX + 14;
        int y = panelY + 12;

        graphics.drawString(this.font, "Changed Extras", contentX, y, TITLE_COLOR, false);
        y += 14;

        graphics.fill(contentX, y, panelX + panelWidth - 14, y + 1, SEPARATOR_COLOR);
        y += 10;

        String prompt = options.size() == 1 ? "Your assigned variant:" : "Select your assigned variant:";
        graphics.drawString(this.font, prompt, contentX, y, TEXT_COLOR, false);
        y += 12;
        graphics.drawString(this.font, "Press Yes to spawn as it, or No to stay human.", contentX, y, MUTED_COLOR, false);

        for (int i = 0; i < options.size(); i++) {
            Rect rect = optionRects[i];
            boolean selected = i == selectedIndex;
            boolean hovered = rect.contains(mouseX, mouseY);
            int bg = selected ? OPTION_BG_SELECTED : (hovered ? OPTION_BG_HOVER : OPTION_BG);
            int border = selected ? OPTION_BORDER_SELECTED : BUTTON_BORDER;
            int textColor = selected ? OPTION_TEXT_SELECTED : OPTION_TEXT;

            graphics.fill(rect.x() - 1, rect.y() - 1, rect.x() + rect.width() + 1, rect.y() + rect.height() + 1, border);
            graphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), bg);

            ItemStack displayItem = i < displayItems.size() ? displayItems.get(i) : ItemStack.EMPTY;
            int itemBoxWidth = displayItem.isEmpty() ? 0 : 40;
            int labelMaxWidth = rect.width() - 12 - itemBoxWidth;
            String prefix = selected ? "> " : "  ";
            String label = prefix + options.get(i).displayName();
            String trimmed = this.font.plainSubstrByWidth(label, Math.max(40, labelMaxWidth));
            graphics.drawString(this.font, trimmed, rect.x() + 6, rect.y() + 6, textColor, false);

            if (!displayItem.isEmpty()) {
                drawItemReward(graphics, rect, displayItem);
            }
        }

        drawActionButton(graphics, yesButton, "Yes", YES_COLOR, YES_BG, YES_BG_HOVER, mouseX, mouseY);
        drawActionButton(graphics, noButton, "No", NO_COLOR, NO_BG, NO_BG_HOVER, mouseX, mouseY);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawItemReward(GuiGraphics graphics, Rect row, ItemStack stack) {
        int boxW = 38;
        int boxH = 16;
        int boxX = row.x() + row.width() - boxW - 2;
        int boxY = row.y() + (row.height() - boxH) / 2;

        graphics.fill(boxX - 1, boxY - 1, boxX + boxW + 1, boxY + boxH + 1, ITEM_BOX_BORDER);
        graphics.fill(boxX, boxY, boxX + boxW, boxY + boxH, ITEM_BOX_BG);

        String count = "+" + stack.getCount();
        graphics.drawString(this.font, count, boxX + 3, boxY + 4, ITEM_COUNT_COLOR, false);

        // Render a small item icon (16x16) on the right side of the tiny box.
        int iconX = boxX + boxW - 17;
        int iconY = boxY;
        graphics.renderItem(stack, iconX, iconY);
    }

    private void drawActionButton(GuiGraphics graphics, Rect rect, String label, int textColor, int bg, int hoverBg, int mouseX, int mouseY) {
        boolean hovered = rect.contains(mouseX, mouseY);
        int fill = hovered ? hoverBg : bg;
        graphics.fill(rect.x() - 1, rect.y() - 1, rect.x() + rect.width() + 1, rect.y() + rect.height() + 1, BUTTON_BORDER);
        graphics.fill(rect.x(), rect.y(), rect.x() + rect.width(), rect.y() + rect.height(), fill);
        int textX = rect.x() + (rect.width() - this.font.width(label)) / 2;
        int textY = rect.y() + (rect.height() - this.font.lineHeight) / 2 + 1;
        graphics.drawString(this.font, label, textX, textY, textColor, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        if (yesButton.contains(mouseX, mouseY)) {
            confirm();
            return true;
        }
        if (noButton.contains(mouseX, mouseY)) {
            decline();
            return true;
        }

        for (int i = 0; i < optionRects.length; i++) {
            if (optionRects[i].contains(mouseX, mouseY)) {
                this.selectedIndex = i;
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void confirm() {
        if (answered || options.isEmpty()) return;
        answered = true;
        String formId = options.get(Math.max(0, Math.min(selectedIndex, options.size() - 1))).formId();
        ChangedExtrasNetwork.INSTANCE.sendToServer(new VariantChoicePacket(true, formId));
        this.onClose();
    }

    private void decline() {
        if (answered) return;
        answered = true;
        ChangedExtrasNetwork.INSTANCE.sendToServer(new VariantChoicePacket(false, ""));
        this.onClose();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        if (!answered) {
            answered = true;
            ChangedExtrasNetwork.INSTANCE.sendToServer(new VariantChoicePacket(false, ""));
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int computePanelHeight() {
        int listHeight = Math.max(1, options.size()) * 24;
        // top padding + title + separator + gap + two lines + gap + list + gap + buttons + bottom padding
        return 12 + 14 + 10 + 12 + 12 + 10 + listHeight + 14 + 18 + 12;
    }

    private record Rect(int x, int y, int width, int height) {
        static final Rect EMPTY = new Rect(0, 0, 0, 0);

        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }
}
