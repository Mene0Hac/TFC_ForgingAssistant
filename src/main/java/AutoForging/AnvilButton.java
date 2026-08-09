package AutoForging;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.dries007.tfc.common.container.AnvilContainer;

import java.util.List;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        value = Dist.CLIENT
)
public class AnvilButton {

    private static final ResourceLocation BUTTON_TEXTURE = new ResourceLocation("tfcforgingassistant", "textures/gui/auto_forge_button.png");

    private static ImageButton forgeButton;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        if (!(screen.getMenu() instanceof AnvilContainer)) {
            return;
        }

        // Обновленные координаты:
        // x + 14 - стандартный отступ для крайнего левого слота в TFC/Minecraft
        // y + 26 - сдвигаем чуть ниже текста "Наковальня"
        int x = screen.getGuiLeft() + 21;
        int y = screen.getGuiTop() + 19;

        // Создаем кнопку-картинку размером 18x18
        forgeButton = new ImageButton(
                x, y,
                18, 18, // Ширина и высота кнопки на экране (18x18)
                0, 0,   // Координаты начала текстуры
                0,     // Смещение по Y при наведении (18 пикселей)
                BUTTON_TEXTURE,
                18, 36, // Общий размер нового файла текстуры (18x36)
                button -> {
                    System.out.println("[TFC] AUTO FORGE");
                    System.out.println("[TFC FORGING ASSISTANT] BUTTON CLICKED");

                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.sendSystemMessage(
                                Component.literal("[TFC DEBUG] КНОПКА НАЖАТА!")
                        );

                        List<ForgeStep> moves = List.of(
                                ForgeStep.DRAW,
                                ForgeStep.HIT_LIGHT,
                                ForgeStep.PUNCH
                        );

                        ForgeAutomation.start(moves);
                    }
                },


                Component.literal("Auto Forge")
        );

        forgeButton.setTooltip(Tooltip.create(Component.literal("Auto Forge")));

        event.addListener(forgeButton);
    }
}