package com.example.tfcforgingassistant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.List;

public class DebugScreen extends Screen {

    private final ItemStack stack;
    private final Screen previousScreen;
    private final List<String> infoLines = new ArrayList<>();

    public DebugScreen(ItemStack stack, Screen previousScreen) {
        super(Component.literal("TFC Debug Screen"));
        this.stack = stack;
        this.previousScreen = previousScreen;
    }


    @Override
    protected void init() {
        super.init();
        infoLines.clear();

        infoLines.add("========== TFC DEBUG ==========");
        infoLines.add("Предмет: " + stack.getHoverName().getString());

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        infoLines.add("ID: " + itemId);
        infoLines.add("Количество: " + stack.getCount());

        if (stack.isDamageableItem()) {
            infoLines.add("Прочность: " + stack.getDamageValue() + " / " + stack.getMaxDamage());
        } else {
            infoLines.add("Прочность: нет");
        }

        // TFC Forging Capability
        Forging forging = ForgingCapability.get(stack);
        if (forging != null) {
            infoLines.add("");
            infoLines.add("--- Forging Capability ---");
            infoLines.add("Work: " + forging.getWork());
            infoLines.add("Target: " + forging.getWorkTarget());
            infoLines.add("Всего действий (Steps): " + forging.getSteps().total());
        } else {
            infoLines.add("");
            infoLines.add("Forging capability: NULL");
        }

        // NBT Данные
        CompoundTag tag = stack.getTag();
        infoLines.add("");
        infoLines.add("--- NBT ---");
        if (tag != null) {
            // Разбиваем длинную строку NBT, если она слишком большая
            String nbtString = tag.toString();
            infoLines.add(nbtString.length() > 100 ? nbtString.substring(0, 100) + "..." : nbtString);

            CompoundTag forgingTag = stack.getTagElement("tfc:forging");
            if (forgingTag != null) {
                infoLines.add("tfc:forging: " + forgingTag.toString());
            }
        } else {
            infoLines.add("<None>");
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //background
        this.renderBackground(graphics);

        int x = 20;
        int y = 20;
        int lineHeight = this.font.lineHeight + 2;

        // Подсказка для закрытия
        graphics.drawString(this.font, "Нажмите ESC или Инвентарь, чтобы закрыть", x, y, 0xAAAAAA, false);
        y += lineHeight * 2;

        // Отрисовка всех собранных строк
        for (String line : infoLines) {
            graphics.drawString(this.font, line, x, y, 0xFFFFFF, false);
            y += lineHeight;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        // Возвращаем предыдущий экран (инвентарь или null, если открыто из мира)
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.previousScreen);
        }
    }

    @Override
    public boolean isPauseScreen() {
        // Установите false, если не хотите, чтобы игра ставилась на паузу в одиночном режиме
        return false;
    }
}