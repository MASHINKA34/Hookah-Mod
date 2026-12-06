package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.client.GuideContent.Chapter;
import com.hookahmod.client.GuideContent.Kind;
import com.hookahmod.client.GuideContent.Page;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class GuideScreen extends Screen {
    private static final ResourceLocation PAPER = HookahMod.id("textures/gui/guidebook_open.png");
    // The Aseprite slices share one sheet. Coordinates are native GUI pixels.
    private static final int BOOK_W = 320, BOOK_H = 204, SHEET_H = 248;
    private static final int PLATE_Y = 207, PLATE_W = 97, PLATE_H = 38;
    private static final int RULE_U = 104, RULE_V = 213, RULE_W = 118;
    private static final int LEFT = 21, RIGHT = 172, PAGE_W = 126;
    private static final int TEXT_TOP = 44, INTRO_TOP = 86, TEXT_END = 160;
    private static final int TAB_RISE = 11, ICON_INDENT = 21, LEADING = 10;
    private static final int MIN_ENTRY_GAP = 4, MAX_ENTRY_GAP = 8;
    private static final int INK = 0xFF322B24, GREEN = 0xFF284E40, MUTED = 0xFF66533C;
    private static final int GOLD = 0xFFAC8B58, PALE = 0xFFF9EACB;

    private record Paragraph(ItemStack icon, int height, List<FormattedCharSequence> lines) {}
    private record Leaf(Chapter chapter, Page page, boolean frontispiece, List<Paragraph> paragraphs, int entryGap) {}
    private enum Control { TAB, INDEX, PREVIOUS, NEXT, CONTENTS }

    private final UUID readingId = UUID.randomUUID();
    private final long openedAt = System.nanoTime();
    private final List<Leaf> leaves = new ArrayList<>();
    private final EnumMap<Chapter, Integer> starts = new EnumMap<>(Chapter.class);
    private final List<BookButton> buttons = new ArrayList<>();
    private float scale = 1.0F;
    private int bookX, bookY, spread, contentsLeaf;
    private ItemStack hovered = ItemStack.EMPTY;

    public GuideScreen() {
        super(Component.translatable(GuideContent.PREFIX + "screen_title"));
    }

    @Override
    protected void init() {
        long start = System.nanoTime();
        try {
            scale = Math.min(1F, Math.min(width / (float) BOOK_W, height / (float) (BOOK_H + TAB_RISE + 2)));
            bookX = (int) Math.floor((width / scale - BOOK_W) / 2);
            bookY = TAB_RISE + (int) Math.floor((height / scale - BOOK_H - TAB_RISE) / 2);
            leaves.clear();
            starts.clear();
            buttons.clear();
            for (Chapter chapter : Chapter.values()) {
                starts.put(chapter, leaves.size() / 2);
                for (Page page : GuideContent.pages(chapter)) {
                    if (page.kind() == Kind.CONTENTS) contentsLeaf = leaves.size();
                    layOutPage(chapter, page);
                }
                // A chapter tab always opens on a left-hand page, including with larger resource-pack fonts.
                if (leaves.size() % 2 != 0) leaves.add(new Leaf(chapter, null, false, List.of(), 0));
            }

            spread = Math.clamp(spread, 0, leaves.size() / 2 - 1);
            createControls();
            updateControls();
            HookahMod.LOGGER.info("Guidebook ready reading={} player={} language={} viewport={}x{} scale={} spreads={} texture={} elapsedMs={}",
                    readingId, minecraft.player == null ? "menu" : minecraft.player.getUUID(),
                    minecraft.getLanguageManager().getSelected(), width, height, scale, leaves.size() / 2,
                    PAPER, elapsed(start));
        } catch (RuntimeException failure) {
            HookahMod.LOGGER.error("Guidebook layout failed reading={} viewport={}x{} spread={}", readingId, width, height, spread, failure);
            throw failure;
        }
    }

    private void layOutPage(Chapter chapter, Page page) {
        int firstLeaf = leaves.size();
        boolean illustration = page.kind() == Kind.INTRO;
        int y = illustration ? INTRO_TOP : TEXT_TOP;
        List<Paragraph> paragraphs = new ArrayList<>();
        for (var entry : page.entries()) {
            int indent = entry.icon().isEmpty() ? 0 : ICON_INDENT;
            List<FormattedCharSequence> lines = font.split(entry.text(), PAGE_W - indent);
            for (int first = 0; first < lines.size();) {
                int remaining = lines.size() - first;
                int iconHeight = entry.icon().isEmpty() ? 0 : 16;
                if (!paragraphs.isEmpty() && y + Math.max(iconHeight, textHeight(remaining)) > TEXT_END) {
                    finishLeaf(chapter, page, illustration, paragraphs, y - MIN_ENTRY_GAP);
                    paragraphs.clear();
                    illustration = false;
                    y = TEXT_TOP;
                }
                int count = Math.min(remaining, 1 + (TEXT_END - y - font.lineHeight) / LEADING);
                int height = Math.max(iconHeight, textHeight(count));
                paragraphs.add(new Paragraph(entry.icon(), height, List.copyOf(lines.subList(first, first + count))));
                y += height + MIN_ENTRY_GAP;
                first += count;
            }
        }
        finishLeaf(chapter, page, illustration, paragraphs, y - MIN_ENTRY_GAP);
        HookahMod.LOGGER.debug("Guidebook typeset reading={} chapter={} page={} entries={} leaves={}",
                readingId, chapter, page.key(), page.entries().size(), leaves.size() - firstLeaf);
    }

    private void finishLeaf(Chapter chapter, Page page, boolean illustration, List<Paragraph> paragraphs, int bottom) {
        int breaks = paragraphs.size() - 1;
        int gap = MIN_ENTRY_GAP;
        if (breaks > 0) {
            // Use spare paper for breathing room once all entries on this leaf have been measured.
            gap = Math.min(MAX_ENTRY_GAP, MIN_ENTRY_GAP + (TEXT_END - bottom) / breaks);
        }
        leaves.add(new Leaf(chapter, page, illustration, List.copyOf(paragraphs), gap));
        HookahMod.LOGGER.debug("Guidebook leaf spaced reading={} page={} entries={} rules={} gapPx={}",
                readingId, page.key(), paragraphs.size(), Math.max(0, breaks), gap);
    }

    private int textHeight(int lines) {
        return font.lineHeight + (lines - 1) * LEADING;
    }

    private void createControls() {
        int tab = 0;
        int row = 0;
        int indexX = bookX + (contentsLeaf % 2 == 0 ? LEFT : RIGHT);
        for (Chapter chapter : Chapter.values()) {
            add(Control.TAB, chapter, bookX + 12 + tab++ * 60, bookY - TAB_RISE, 56, 15, chapter.label);
            if (chapter != Chapter.OVERVIEW) {
                Component label = Component.translatable(GuideContent.PREFIX + "index_entry", chapter.contentsLabel, starts.get(chapter) * 2 + 1);
                add(Control.INDEX, chapter, indexX, bookY + TEXT_TOP + row++ * 27, PAGE_W, 24, label);
            }
        }
        add(Control.PREVIOUS, null, bookX + LEFT, bookY + 159, 21, 15, key("previous"));
        add(Control.NEXT, null, bookX + RIGHT + PAGE_W - 21, bookY + 159, 21, 15, key("next"));
        add(Control.CONTENTS, null, bookX + 93, bookY + 159, 57, 15, key("contents_button"));
    }

    private static Component key(String suffix) {
        return Component.translatable(GuideContent.PREFIX + suffix);
    }

    private void add(Control type, Chapter chapter, int x, int y, int w, int h, Component label) {
        buttons.add(addRenderableWidget(new BookButton(type, chapter, x, y, w, h, label)));
    }

    private void activate(Control type, Chapter chapter) {
        int target = switch (type) {
            case TAB, INDEX -> starts.get(chapter);
            case PREVIOUS -> spread - 1;
            case NEXT -> spread + 1;
            case CONTENTS -> contentsLeaf / 2;
        };
        turnTo(target, type.name());
    }

    private void turnTo(int target, String input) {
        long start = System.nanoTime();
        int next = Math.clamp(target, 0, leaves.size() / 2 - 1);
        if (next == spread) {
            HookahMod.LOGGER.debug("Guidebook at page boundary reading={} input={} requested={} spread={}", readingId, input, target, spread);
            return;
        }
        int previous = spread;
        spread = next;
        hovered = ItemStack.EMPTY;
        updateControls();
        HookahMod.LOGGER.info("Guidebook turned reading={} input={} fromPage={} toPage={} chapter={} elapsedMs={}",
                readingId, input, previous * 2 + 1, spread * 2 + 1, leaves.get(spread * 2).chapter(), elapsed(start));
    }

    private void updateControls() {
        boolean atContents = spread == contentsLeaf / 2;
        for (BookButton button : buttons) {
            button.visible = switch (button.type) {
                case INDEX -> atContents;
                case CONTENTS -> !atContents;
                default -> true;
            };
            button.active = button.visible && switch (button.type) {
                case PREVIOUS -> spread > 0;
                case NEXT -> spread + 1 < leaves.size() / 2;
                case TAB -> spread != starts.get(button.chapter);
                default -> true;
            };
            if (!button.active && getFocused() == button) setFocused(null);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        hovered = ItemStack.EMPTY;
        int mx = (int) Math.floor(mouseX / scale), my = (int) Math.floor(mouseY / scale);
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1F);
        for (BookButton button : buttons) if (button.type == Control.TAB) button.render(g, mx, my, delta);
        g.blit(PAPER, bookX, bookY, 0, 0, BOOK_W, BOOK_H, BOOK_W, SHEET_H);
        drawLeaf(g, spread * 2, bookX + LEFT, mx, my);
        drawLeaf(g, spread * 2 + 1, bookX + RIGHT, mx, my);
        for (BookButton button : buttons) if (button.type != Control.TAB) button.render(g, mx, my, delta);
        g.pose().popPose();
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mouseX, mouseY);
    }

    private void drawLeaf(GuiGraphics g, int index, int x, int mx, int my) {
        Leaf leaf = leaves.get(index);
        if (leaf.page() == null) return;
        int centre = x + PAGE_W / 2;
        var title = font.split(leaf.page().title().copy().withStyle(ChatFormatting.BOLD), PAGE_W);
        int titleY = bookY + 22 - (title.size() - 1) * LEADING;
        for (var line : title) {
            g.drawString(font, line, centre - font.width(line) / 2, titleY, GREEN, false);
            titleY += LEADING;
        }
        if (leaf.frontispiece()) {
            g.blit(PAPER, centre - PLATE_W / 2, bookY + 43, 0, PLATE_Y, PLATE_W, PLATE_H, BOOK_W, SHEET_H);
        }
        if (leaf.page().kind() == Kind.CONTENTS) {
            Component hint = key("index_hint");
            g.drawString(font, hint, centre - font.width(hint) / 2, bookY + 151, MUTED, false);
        }
        int top = bookY + (leaf.frontispiece() ? INTRO_TOP : TEXT_TOP);
        for (int i = 0; i < leaf.paragraphs().size(); i++) {
            Paragraph paragraph = leaf.paragraphs().get(i);
            if (i > 0) {
                int ruleY = top - (leaf.entryGap() + 1) / 2;
                g.blit(PAPER, x + (PAGE_W - RULE_W) / 2, ruleY, RULE_U, RULE_V, RULE_W, 1, BOOK_W, SHEET_H);
            }
            int y = top;
            int textX = x;
            if (!paragraph.icon().isEmpty()) {
                drawItem(g, paragraph.icon(), x, y, mx, my);
                textX += ICON_INDENT;
            }
            for (var line : paragraph.lines()) {
                g.drawString(font, line, textX, y, INK, false);
                y += LEADING;
            }
            top += paragraph.height() + leaf.entryGap();
        }
        String number = Integer.toString(index + 1);
        int folioX = index % 2 == 0 ? x + 23 : x + PAGE_W - 23 - font.width(number);
        g.drawString(font, number, folioX, bookY + 163, MUTED, false);
    }

    private void drawItem(GuiGraphics g, ItemStack stack, int x, int y, int mx, int my) {
        g.renderItem(stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hovered = stack;
    }

    private final class BookButton extends Button {
        private final Control type;
        private final Chapter chapter;
        private final String folio;
        private final List<FormattedCharSequence> indexLines;

        private BookButton(Control type, Chapter chapter, int x, int y, int w, int h, Component label) {
            super(x, y, w, h, label, button -> activate(type, chapter), DEFAULT_NARRATION);
            this.type = type;
            this.chapter = chapter;
            folio = type == Control.INDEX ? Integer.toString(starts.get(chapter) * 2 + 1) : "";
            indexLines = type == Control.INDEX ? font.split(chapter.contentsLabel, w - 30 - font.width(folio)) : List.of();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hot = active && isHoveredOrFocused();
            if (type == Control.TAB) {
                boolean current = leaves.get(spread * 2).chapter() == chapter;
                int face = current ? GREEN : hot ? 0xFFEBD7AA : 0xFFD8C296;
                // The cloth extends under the paper. Only the exposed tab accepts clicks.
                g.fill(x + 2, y, x + w - 2, y + h + 6, 0xFF293A30);
                g.fill(x, y + 2, x + w, y + h + 6, 0xFF293A30);
                g.fill(x + 1, y + 2, x + w - 1, y + h + 6, face);
                g.fill(x + 3, y + 1, x + w - 3, y + 2, hot ? PALE : GOLD);
                centre(g, getMessage(), x + w / 2, y + 5, current ? PALE : INK);
            } else if (type == Control.INDEX) {
                if (hot) g.fill(x, y, x + w, y + h, 0x252A674D);
                drawItem(g, chapter.icon, x + 2, y + 3, mx, my);
                int labelX = x + 23;
                int labelY = y + (h - textHeight(indexLines.size())) / 2;
                for (var line : indexLines) {
                    g.drawString(font, line, labelX, labelY, hot ? GREEN : INK, false);
                    labelY += LEADING;
                }
                int lastLineY = labelY - LEADING;
                int numberX = x + w - 3 - font.width(folio);
                for (int px = labelX + font.width(indexLines.getLast()) + 5; px < numberX - 3; px += 4) {
                    g.fill(px, lastLineY + 6, px + 1, lastLineY + 7, GOLD);
                }
                g.drawString(font, folio, numberX, lastLineY, MUTED, false);
                g.fill(x + 2, y + h - 1, x + w - 2, y + h, 0x345C513A);
            } else if (type == Control.CONTENTS) {
                centre(g, getMessage(), x + w / 2, y + 4, hot ? GREEN : MUTED);
                if (hot) g.fill(x + 4, y + h - 1, x + w - 4, y + h, GOLD);
            } else {
                int direction = type == Control.NEXT ? 1 : -1;
                int cx = x + w / 2, cy = y + h / 2;
                int colour = !active ? 0xFFB7A786 : hot ? GREEN : MUTED;
                g.fill(cx - 5, cy, cx + 6, cy + 2, colour);
                for (int step = 0; step < 4; step++) {
                    int px = cx + (2 + step) * direction;
                    g.fill(px, cy - 3 + step, px + 1, cy + 5 - step, colour);
                }
            }
        }

        private void centre(GuiGraphics g, Component text, int x, int y, int colour) {
            g.drawString(font, text, x - font.width(text) / 2, y, colour, false);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return super.mouseClicked(x / scale, y / scale, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return super.mouseReleased(x / scale, y / scale, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return super.mouseDragged(x / scale, y / scale, button, dx / scale, dy / scale);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (dy == 0) return super.mouseScrolled(x / scale, y / scale, dx, dy);
        turnTo(spread + (dy < 0 ? 1 : -1), "wheel");
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            turnTo(spread + (key == GLFW.GLFW_KEY_LEFT ? -1 : 1), "arrow");
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        HookahMod.LOGGER.info("Guidebook closed reading={} lastPage={} elapsedMs={}", readingId, spread * 2 + 1, elapsed(openedAt));
        super.removed();
    }

    private static long elapsed(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
