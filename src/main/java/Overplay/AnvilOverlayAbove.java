package Overplay;

import ForgingAssistant.DebugEvents;
import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.container.AnvilContainer;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Objects;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        value = Dist.CLIENT
)
public class AnvilOverlayAbove {

    @SubscribeEvent
    public static void onRenderScreen(ScreenEvent.Render.Post event) {

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }


        if (Objects.equals(DebugEvents.helperFlag, "above")) {
            GuiGraphics graphics = event.getGuiGraphics();

            if (!(screen.getMenu() instanceof AnvilContainer menu)) {
                return;
            }

            ItemStack stack = menu.getSlot(0).getItem(); //main slot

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

            drawForgePanel(graphics, screen,level ,forging,recipe);
        }
    }

    private static void drawForgePanel(
            GuiGraphics graphics,
            AbstractContainerScreen<?> screen,
            Level level,
            Forging forging,
            AnvilRecipe recipe
    ) {
        try {
            int left = screen.getGuiLeft();

            int panelX = left;
            int panelY = screen.getGuiTop() - 60;

            int width = screen.getXSize();
            int height = 55;

            // Фон
            graphics.fill(
                    panelX,
                    panelY,
                    panelX + width,
                    panelY + height,
                    0xDD111111
            );

// Верхняя граница
            graphics.fill(
                    panelX,
                    panelY,
                    panelX + width,
                    panelY + 1,
                    0xFFFFFFFF
            );

// Нижняя граница
            graphics.fill(
                    panelX,
                    panelY + height - 1,
                    panelX + width,
                    panelY + height,
                    0xFFFFFFFF
            );

// Левая граница
            graphics.fill(
                    panelX,
                    panelY,
                    panelX + 1,
                    panelY + height,
                    0xFFFFFFFF
            );

// Правая граница
            graphics.fill(
                    panelX + width - 1,
                    panelY,
                    panelX + width,
                    panelY + height,
                    0xFFFFFFFF
            );

            // Заголовок
            graphics.drawString(
                    screen.getMinecraft().font,
                    "TFC Forging Assistant",
                    panelX + 5,
                    panelY + 5,
                    0xFFFFFF00
            );

            panelY += 13;

            ItemStack resultStack = recipe.getResultItem(level.registryAccess());

            String resultName = resultStack.getHoverName().getString();

            graphics.drawString(
                    screen.getMinecraft().font,
                    //"Target: " + forging.getWorkTarget(),
                    resultName,
                    panelX+5,
                    panelY+5,
                    0xFFFFFFFF
            );

            panelY += 13;

            ForgeRule[] rules = recipe.getRules();

            List<String> Process = RuleProcessor.searchProcess(forging.getWork(),forging.getWorkTarget(), rules);

            graphics.drawString(
                    screen.getMinecraft().font,
                    RuleProcessor.Optimizer(Process.get(0)),
                    panelX+5,
                    panelY+5,
                    0xFFFFFFFF

            );
            // ------------- redo (mb)
            panelY += 11;

            graphics.drawString(
                    screen.getMinecraft().font,
                    Process.get(1),
                    panelX+5,
                    panelY+5,
                    0xFFFFFFFF

            );
            // --------------
        } catch (Exception e) {
        }
    }
}