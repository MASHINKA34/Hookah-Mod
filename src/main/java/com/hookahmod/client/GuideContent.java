package com.hookahmod.client;

import com.hookahmod.config.HookahConfig;
import com.hookahmod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import com.hookahmod.PlatformHooks;

import java.util.List;

final class GuideContent {
    static final String PREFIX = "guide.hookahmod.";

    private GuideContent() {}

    enum Chapter {
        OVERVIEW("overview", ModItems.GUIDEBOOK.get()),
        HOOKAH("hookah", ModItems.HOOKAH.get()),
        TOBACCO("tobacco", ModItems.HOOKAH_TOBACCO.get()),
        EFFECTS("effects", ModItems.TONOMETER.get()),
        WORLD("world", ModItems.TOBACCO_SEED.get());

        final Component label;
        final Component contentsLabel;
        final ItemStack icon;

        Chapter(String key, ItemLike item) {
            label = Component.translatable(PREFIX + "chapter." + key);
            contentsLabel = key.equals("overview") ? label : Component.translatable(PREFIX + "index." + key);
            icon = new ItemStack(item);
        }
    }

    enum Kind { INTRO, CONTENTS, NOTES }

    record Entry(ItemStack icon, Component text) {}
    record Page(String key, Kind kind, List<Entry> entries) {
        Component title() {
            return Component.translatable(PREFIX + key + ".title");
        }
    }

    static List<Page> pages(Chapter chapter) {
        return switch (chapter) {
            case OVERVIEW -> List.of(
                    new Page("intro", Kind.INTRO, List.of(note("intro.craft"), note("intro.open"))),
                    new Page("contents", Kind.CONTENTS, List.of()));
            case HOOKAH -> List.of(
                    page("setup",
                            entry(ModItems.SHORT_HOOKAH_HOSE.get(), "setup.hose"),
                            entry(ModItems.HOOKAH_TOBACCO.get(), "setup.fill"),
                            entry(ModItems.HOOKAH_MOUTHPIECE.get(), "setup.claim", Component.translatable("gui.hookahmod.btn_take"))),
                    page("draw",
                            entry(ModItems.HOOKAH_MOUTHPIECE.get(), "draw.hold"),
                            note("draw.release"),
                            entry(ModItems.LONG_HOOKAH_HOSE.get(), "draw.share", Component.translatable("gui.hookahmod.btn_release"))),
                    page("supplies",
                            entry(ModItems.HOOKAH_CHARCOAL.get(), "supplies.coal"),
                            entry(ModItems.HOOKAH_WATER_BOTTLE.get(), "supplies.water"),
                            entry(ModItems.LONG_HOOKAH_HOSE.get(), "supplies.reach", HookahConfig.shortHoseRange, HookahConfig.longHoseRange)),
                    page("worn",
                            note("worn.equip"),
                            note("worn.open", Component.keybind("key.hookahmod.open_worn_hookah")),
                            note("worn.place"),
                            entry(ModItems.HOOKAH_NETHERITE.get(), "worn.armour")));
            case TOBACCO -> List.of(
                    page("flavours",
                            entry(ModItems.TOBACCO_APPLE.get(), "flavours.apple"),
                            entry(ModItems.TOBACCO_HONEY.get(), "flavours.honey"),
                            entry(ModItems.TOBACCO_MINT.get(), "flavours.mint"),
                            entry(ModItems.TOBACCO_LAVENDER.get(), "flavours.lavender")),
                    page("travel",
                            entry(ModItems.TOBACCO_CITRUS.get(), "travel.citrus"),
                            entry(ModItems.TOBACCO_COFFEE.get(), "travel.coffee"),
                            entry(ModItems.TOBACCO_MINER.get(), "travel.miner"),
                            entry(ModItems.TOBACCO_TRAVELER.get(), "travel.traveler"),
                            entry(ModItems.TOBACCO_FISHER.get(), "travel.fisher")),
                    page("combat",
                            entry(ModItems.TOBACCO_POISON.get(), "combat.poison"),
                            entry(ModItems.TOBACCO_FIRE.get(), "combat.fire"),
                            entry(ModItems.TOBACCO_ICE.get(), "combat.ice"),
                            entry(ModItems.TOBACCO_HEAL.get(), "combat.heal")),
                    page("special",
                            entry(ModItems.TOBACCO_ABYSS.get(), "special.abyss"),
                            entry(ModItems.TOBACCO_HASHISH.get(), "special.hashish"),
                            entry(ModItems.TOBACCO_PALPALYCH.get(), "special.palych")));
            case EFFECTS -> List.of(
                    page("meter",
                            entry(ModItems.TONOMETER.get(), "meter.read"),
                            note("meter.gain"),
                            note("meter.decay")),
                    page("stages", note("stages.sober"), note("stages.relaxed"), note("stages.high"),
                            note("stages.trip"), note("stages.overdose")));
            case WORLD -> {
                boolean croptopia = PlatformHooks.isLoaded("croptopia");
                yield List.of(
                        page("garden",
                                entry(ModItems.TOBACCO_SEED.get(), "garden.seeds"),
                                entry(ModItems.HOOKAH_TOBACCO.get(), "garden.harvest"),
                                entry(ModItems.MINT.get(), "garden.blend")),
                        page("recipes",
                                entry(ModItems.TOBACCO_CITRUS.get(), croptopia ? "recipes.citrus_croptopia" : "recipes.citrus"),
                                entry(ModItems.TOBACCO_COFFEE.get(), croptopia ? "recipes.coffee_croptopia" : "recipes.coffee"),
                                entry(ModItems.GUIDEBOOK.get(), "recipes.book"),
                                note("recipes.jei")));
            }
        };
    }

    private static Page page(String key, Entry... entries) {
        return new Page(key, Kind.NOTES, List.of(entries));
    }

    private static Entry entry(ItemLike item, String key, Object... args) {
        return new Entry(new ItemStack(item), Component.translatable(PREFIX + key, args));
    }

    private static Entry note(String key, Object... args) {
        return new Entry(ItemStack.EMPTY, Component.translatable(PREFIX + key, args));
    }
}
