package Overplay;

import ForgingAssistant.DebugEvents;
import jdk.dynalink.beans.StaticClass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.dries007.tfc.client.screen.AnvilScreen;
import net.dries007.tfc.common.container.AnvilContainer;
import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeSteps;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import java.util.List;
import java.util.Objects;
import Statistics.ForgingCounter;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class AnvilOverlayLeft {

    @SubscribeEvent
    public static void onRenderScreen(ScreenEvent.Render.Post event) {

        if(Objects.equals(DebugEvents.helperFlag, "left")) {
            Screen screen = event.getScreen();

            if (!(screen instanceof AnvilScreen)) {
                return;
            }

            if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
                return;
            }

            if (!(containerScreen.getMenu() instanceof AnvilContainer menu)) {
                return;
            }

            ItemStack stack = menu.getSlot(0).getItem(); //main slot

            if (stack.isEmpty()) {
                return;
            }

            Level level = stack.getItem() == null
                    ? null
                    : net.minecraft.client.Minecraft
                    .getInstance()
                    .level;

            if (level == null) {
                return;
            }


            Forging forging =
                    ForgingCapability.get(stack);

            if (forging == null) {
                return;
            }

            AnvilRecipe recipe =
                    forging.getRecipe(level);

            if (recipe == null) {
                return;
            }

            //drawer
            renderDebugInfo(
                    event.getGuiGraphics(),
                    containerScreen,
                    stack,
                    forging,
                    recipe
            );
        }
    }

    private static void renderDebugInfo(
            GuiGraphics graphics,
            AbstractContainerScreen<?> screen,
            ItemStack stack,
            Forging forging,
            AnvilRecipe recipe
    ) {

        try {

            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();

            int width = 150;

            int x = guiLeft - width - 10;
            int y = guiTop + 10;


            int textX = x + 7;
            int textY = y + 7;


            graphics.drawString(
                    screen.getMinecraft().font,
                    "Forging Assistant",
                    textX,
                    textY,
                    0xFFFFFF00
            );

            textY += 14;

            graphics.drawString(
                    screen.getMinecraft().font,
                    stack.getHoverName(),
                    textX,
                    textY,
                    0xFFFFFFFF
            );

            textY += 14;

            int count = -1;

            try{
                String itemId =
                        BuiltInRegistries.ITEM
                                .getKey(stack.getItem())
                                .toString();

                count = ForgingCounter.getCount(itemId);
            } catch (Exception e) {
            }

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Do: " + count,
                    textX,
                    textY,
                    0xFFFFFFFF
            );

            textY += 11;

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Work: " + forging.getWork(),
                    textX,
                    textY,
                    0xFFFFFFFF
            );

            textY += 11;

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Target: " + forging.getWorkTarget(),
                    textX,
                    textY,
                    0xFFFFFFFF
            );

            textY += 11;

            ForgeSteps steps = forging.getSteps();

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Steps: " + steps.total(),
                    textX,
                    textY,
                    0xFFFFFFFF
            );

            textY += 13;

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Rules:",
                    textX,
                    textY,
                    0xFFFFFF00
            );

            ForgeRule[] rules = recipe.getRules();

            textY += 3;

            for (ForgeRule rule : rules) {

                textY += 10;

                graphics.drawString(
                        screen.getMinecraft().font,
                        "- " + rule.name(),
                        textX,
                        textY,
                        0xFFFFFFFF
                );
            }
            textY += 13;

            graphics.drawString(
                    screen.getMinecraft().font,
                    "Process:",
                    textX,
                    textY,
                    0xFFFFFF00
            );

            textY += 13;

            List<String> Process = RuleProcessor.searchProcess(forging.getWork(),forging.getWorkTarget(), rules);

            graphics.drawString(
                    screen.getMinecraft().font,
                    RuleProcessor.Optimizer(Process.get(0)),
                    textX,
                    textY,
                    0xFFFFFFFF

            );
            // ------------- redo (mb)
            textY += 11;

            graphics.drawString(
                    screen.getMinecraft().font,
                    Process.get(1),
                    textX,
                    textY,
                    0xFFFFFFFF

            );
            // --------------

            int height = textY - y + 13;

            //background
            graphics.fill(
                    x,
                    y,
                    x + width,
                    y + height,
                    0xDD111111
            );

            graphics.fill(
                    x,
                    y,
                    x + width,
                    y + 1,
                    0xFFFFFFFF
            );

            graphics.fill(
                    x,
                    y + height - 1,
                    x + width,
                    y + height,
                    0xFFFFFFFF
            );

            graphics.fill(
                    x,
                    y,
                    x + 1,
                    y + height,
                    0xFFFFFFFF
            );

            graphics.fill(
                    x + width - 1,
                    y,
                    x + width,
                    y + height,
                    0xFFFFFFFF
            );

        } catch (Exception e) {
        }
    }


}