package com.hookahmod.item;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;

/** 1.12 applies item settings on the instance immediately after construction. */
public class LegacyItem extends Item {
    public static final class Properties {
        private CreativeTabs tab;
        private int size = 64;

        public Properties tab(CreativeTabs tab) { this.tab = tab; return this; }
        public Properties stacksTo(int size) { this.size = size; return this; }
        void apply(Item item) { item.setCreativeTab(tab).setMaxStackSize(size); }
    }

    public LegacyItem(Properties properties) { properties.apply(this); }

    public static class Placed extends ItemBlock {
        public Placed(Block block, Properties properties) {
            super(block);
            properties.apply(this);
        }

        @Override public String getTranslationKey() { return "item.hookahmod." + getRegistryName().getPath(); }
        @Override public String getTranslationKey(ItemStack stack) { return getTranslationKey(); }
    }

    public static final class Seeds extends ItemSeeds {
        public Seeds(Block crop, Properties properties) {
            super(crop, Blocks.FARMLAND);
            properties.apply(this);
        }
    }
}
