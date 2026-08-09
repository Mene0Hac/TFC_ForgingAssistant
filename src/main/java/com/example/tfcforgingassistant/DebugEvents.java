package com.example.tfcforgingassistant;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.ForgeSteps;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import java.util.List;
import java.util.Objects;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class DebugEvents {
    public static String helperFlag = "above";
    private static long seed = 0L;

    @SubscribeEvent
    public void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) return;

        InputConstants.Key inputKey = InputConstants.getKey(event.getKeyCode(), event.getScanCode());

        // do in gui
        if (ClientKeybinds.FORGE_KEY.isActiveAndMatches(inputKey)) {

            if (mc.screen instanceof DebugScreen) return;

            ItemStack stack = getHoveredItem(mc);

            if (stack.isEmpty()) {
                stack = mc.player.getMainHandItem();
            }

            if (!stack.isEmpty()) {
                mc.setScreen(new DebugScreen(stack.copy(), mc.screen));
                event.setCanceled(true); // Предотвращаем передачу нажатия дальше
            }
        }

        if (ClientKeybinds.DEBUG_KEY.isActiveAndMatches(inputKey)) {
            if (Objects.equals(DebugEvents.helperFlag, "above")){
                DebugEvents.helperFlag="left";
            } else if (Objects.equals(DebugEvents.helperFlag, "left")) {
                DebugEvents.helperFlag="none";
            }else{
                DebugEvents.helperFlag="above";
            }
        }
    }

    // no gui
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {

        Minecraft mc = Minecraft.getInstance();

        if (event.phase != TickEvent.Phase.END)
            return;

        if (mc.player == null || mc.level == null)
            return;

        while (ClientKeybinds.DEBUG_KEY.consumeClick()) {

            if (Objects.equals(DebugEvents.helperFlag, "above")){
                DebugEvents.helperFlag="left";
            } else if (Objects.equals(DebugEvents.helperFlag, "left")) {
                DebugEvents.helperFlag="none";
            }else{
                DebugEvents.helperFlag="above";
            }
            send(mc.player,DebugEvents.helperFlag);

            //for debug
            //if (mc.hasSingleplayerServer()) {DebugEvents.seed = mc.getSingleplayerServer().overworld().getSeed();}
            //dumpHeldItem(mc);
        }

        while (ClientKeybinds.FORGE_KEY.consumeClick()) {
            LocalPlayer player = mc.player;
            if (player == null) continue;

            ItemStack stack = player.getMainHandItem();

            if (!stack.isEmpty()) {
                mc.setScreen(new DebugScreen(stack.copy(), mc.screen));
            }
        }
    }

    private static ItemStack getHoveredItem(Minecraft mc) {
        if (!(mc.screen instanceof AbstractContainerScreen<?> screen)) {
            return ItemStack.EMPTY;
        }

        double mouseX = mc.mouseHandler.xpos()
                * mc.getWindow().getGuiScaledWidth()
                / mc.getWindow().getScreenWidth();

        double mouseY = mc.mouseHandler.ypos()
                * mc.getWindow().getGuiScaledHeight()
                / mc.getWindow().getScreenHeight();

        for (Slot slot : screen.getMenu().slots) {
            if (isMouseOverSlot(screen, slot, mouseX, mouseY)) {
                return slot.getItem();
            }
        }

        return ItemStack.EMPTY;
    }

    private static boolean isMouseOverSlot(
            AbstractContainerScreen<?> screen,
            Slot slot,
            double mouseX,
            double mouseY
    ) {
        int x = screen.getGuiLeft() + slot.x;
        int y = screen.getGuiTop() + slot.y;

        return mouseX >= x
                && mouseX < x + 16
                && mouseY >= y
                && mouseY < y + 16;
    }

    // debugging method
    private static void dumpHeldItem(Minecraft mc) {
        LocalPlayer player = mc.player;
        Level level = mc.level;

        ItemStack stack = player.getMainHandItem();

        if (stack.isEmpty()) {
            player.sendSystemMessage(
                    Component.literal("[TFC DEBUG] В правой руке ничего нет.")
            );
            return;
        }

        send(player, "========== TFC DEBUG ==========");
        send(player, "Предмет: " + stack.getHoverName().getString());

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        send(player, "ID: " + itemId);
        send(player, "Количество: " + stack.getCount());

        if (stack.isDamageableItem()) {
            send(player, "Прочность: " + stack.getDamageValue() + " / " + stack.getMaxDamage());
        } else {
            send(player, "Прочность: нет");
        }

        CompoundTag tag = stack.getTag();
        if (tag == null) {
            send(player, "NBT: <пусто>");
        } else {
            send(player, "NBT:");
            send(player, tag.toString());
        }

        Forging forging = ForgingCapability.get(stack);
        if (forging == null) {
            send(player, "Forging capability: NULL");
        } else {
            send(player, "Forging capability: OK, " + forging);
            send(player, "Work: " + forging.getWork());
            send(player, "Target: " + forging.getWorkTarget());

            ForgeSteps steps = forging.getSteps();
            send(player, "Всего действий: " + steps.total());
            send(player, "Последний: " + formatStep(steps.last()));
            send(player, "Предпоследний: " + formatStep(steps.secondLast()));
            send(player, "Третий с конца: " + formatStep(steps.thirdLast()));

            AnvilRecipe currentRecipe = forging.getRecipe(level);
            if (currentRecipe == null) {
                send(player, "Текущий рецепт: NULL");
            } else {
                send(player, "Текущий рецепт: " + currentRecipe.getId());
                dumpRecipe(player, level, stack, currentRecipe);
            }
        }

        send(player, "---------- ANVIL RECIPES ----------");
        try {
            List<AnvilRecipe> recipes = AnvilRecipe.getAll(level, stack, Integer.MAX_VALUE);
            send(player, "Найдено рецептов: " + recipes.size());

            if (recipes.isEmpty()) {
                send(player, "Для этого предмета рецепты наковальни не найдены.");
            } else {
                for (int i = 0; i < recipes.size(); i++) {
                    AnvilRecipe recipe = recipes.get(i);
                    send(player, "Рецепт #" + (i + 1) + ": " + recipe.getId());
                    dumpRecipe(player, level, stack, recipe);
                }
            }
        } catch (Exception e) {
            send(player, "Ошибка чтения рецептов: " + e.getClass().getSimpleName());
            send(player, String.valueOf(e.getMessage()));
        }

        send(player, "---------- HOW TO FORGE ----------");
        dumpRecipesByResult(player, level, stack);

        send(player, "---------- tfc:forging ----------");
        CompoundTag forgingTag = stack.getTagElement("tfc:forging");
        if (forgingTag == null) {
            send(player, "tfc:forging: <отсутствует>");
        } else {
            send(player, forgingTag.toString());
        }

        send(player, "---------- SEED ----------");
        try {
            send(player, "Client level seed: " + DebugEvents.seed);
        } catch (Exception e) {
            send(player, "Seed недоступен: " + e.getClass().getSimpleName());
        }

        send(player, "========== END ==========");
    }

    private static void dumpRecipe(
            LocalPlayer player,
            Level level,
            ItemStack stack,
            AnvilRecipe recipe
    ) {
        send(player, "  Min tier: " + recipe.getMinTier());
        send(player, "  Forging bonus: " + recipe.shouldApplyForgingBonus());

        ForgeRule[] rules = recipe.getRules();
        if (rules.length == 0) {
            send(player, "  Rules: <none>");
        } else {
            send(player, "  Rules:");
            for (ForgeRule rule : rules) {
                send(player, "    - " + rule.name());
            }
        }

        try {
            int target = 40 + new XoroshiroRandomSource(DebugEvents.seed)
                    .forkPositional()
                    .fromHashOf(recipe.getId())
                    .nextInt(154 - 2 * 40);

            send(player, "  Calculated target: " + target);

            int optimal = ForgeRule.calculateOptimalStepsToTarget(target, rules);
            send(player, "  Optimal steps: " + optimal);
        } catch (Exception e) {
            send(player, "  Calculated target/steps ERROR: " + e.getMessage());
        }
    }

    private static String formatStep(ForgeStep step) {
        if (step == null) return "NULL";
        return step.name() + " (" + (step.step() >= 0 ? "+" : "") + step.step() + ")";
    }

    private static void send(LocalPlayer player, String text) {
        player.sendSystemMessage(Component.literal("[Forging Assistant] " + text));
    }

    private static void dumpRecipesByResult(
            LocalPlayer player,
            Level level,
            ItemStack heldStack
    ) {
        try {
            int found = 0;
            for (AnvilRecipe recipe : net.dries007.tfc.util.Helpers
                    .getRecipes(level, net.dries007.tfc.common.recipes.TFCRecipeTypes.ANVIL)
                    .values()) {

                ItemStack result = recipe.getResultItem(level.registryAccess());
                if (!ItemStack.isSameItem(result, heldStack)) continue;

                found++;
                send(player, "Recipe #" + found + ": " + recipe.getId());
                dumpRecipe(player, level, heldStack, recipe);
            }

            if (found == 0) {
                send(player, "Рецепт не найден.");
            }
        } catch (Exception e) {
            send(player, "Ошибка поиска рецепта:");
            send(player, e.toString());
        }
    }
}