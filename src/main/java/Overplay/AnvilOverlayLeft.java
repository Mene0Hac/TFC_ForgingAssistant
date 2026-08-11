package Overplay;

import ForgingAssistant.DebugEvents;
import jdk.dynalink.beans.StaticClass;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
                    menu,
                    event.getGuiGraphics(),
                    containerScreen,
                    stack,
                    level,
                    forging,
                    recipe
            );
        }
    }

    private static void renderDebugInfo(
            AnvilContainer menu,
            GuiGraphics graphics,
            AbstractContainerScreen<?> screen,
            ItemStack stack,
            Level level,
            Forging forging,
            AnvilRecipe recipe
    ) {

        try {

            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();

            int width = 170; //150

            int x = guiLeft - width - 10;
            int y = guiTop + 4;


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
                    "Use: "+stack.getHoverName().getString(),
                    textX,
                    textY,
                    0xFFFFFFFF
            );


            ItemStack resultStack = recipe.getResultItem(level.registryAccess());

            String resultName = resultStack.getHoverName().getString();

            ResourceLocation currentId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(resultStack.getItem());
            try {
                textY += 11;

                //String name = Component.translatable(currentId.toLanguageKey("item")).getString();

                graphics.drawString(
                        screen.getMinecraft().font,
                        "Do: " + resultName,
                        textX,
                        textY,
                        0xFFFFFFFF
                );
            } catch (Exception e) {
            }

            textY += 14;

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

            try {
                textY += 11;

                int made = ForgingCounter.getCount(currentId.toString());

                graphics.drawString(
                        screen.getMinecraft().font,
                        "Made: " + made,
                        textX,
                        textY,
                        0xFFFFFFFF
                );

                textY += 11;

                int itemTier = recipe.getMinTier();

                graphics.drawString(
                        screen.getMinecraft().font,
                        "Item tier: "+itemTier,
                        textX,
                        textY,
                        0xFFFFFFFF
                );

                textY += 11;

                AnvilBlockEntity anvil = menu.getBlockEntity();
                int anvilTier = anvil.getTier();

                graphics.drawString(
                        screen.getMinecraft().font,
                        "Anvil tier: "+anvilTier,
                        textX,
                        textY,
                        0xFFFFFFFF
                );
            } catch (Exception e) {
            }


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