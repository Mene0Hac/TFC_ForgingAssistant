package AutoForging;

import Overplay.RuleProcessor;
import Statistics.ForgingCounter;
import net.dries007.tfc.client.screen.AnvilScreen;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.capabilities.forge.ForgeRule;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.dries007.tfc.common.container.AnvilContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        value = Dist.CLIENT
)
public class AnvilButton {

    private static boolean display = true;

    private static final ResourceLocation BUTTON_TEXTURE = new ResourceLocation("tfcforgingassistant", "textures/gui/auto_forge_button.png");

    private static ImageButton forgeButton;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (display) {

            if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
                return;
            }

            if (!(screen.getMenu() instanceof AnvilContainer menu)) {
                return;
            }

            List<Integer> tiers = getInfo(menu); // item_tier, anvil_tier, made
            boolean canWork = false;
            int color = 18;
            int x = screen.getGuiLeft() + 137;
            int y = screen.getGuiTop() + 19;

            boolean isCreative = false;
            if (Minecraft.getInstance().player != null) {
                isCreative = Minecraft.getInstance().player.isCreative();
            }

            if ((false) || (tiers.get(0)<tiers.get(1)) || ((Objects.equals(tiers.get(0), tiers.get(1))) & (tiers.get(2)>0)) ) {
                canWork = true;
                color = 0;
            }

            forgeButton = new ImageButton(
                    x, y,
                    18, 18,
                    0, color,
                    0,  // +18 = new page
                    BUTTON_TEXTURE,
                    18, 36, // 18x36
                    button -> {
                        System.out.println("[TFC] AUTO FORGE");
                        System.out.println("[TFC FORGING ASSISTANT] BUTTON CLICKED");

                        if (Minecraft.getInstance().player != null) {

                            try {

                                Minecraft.getInstance().player.sendSystemMessage(
                                        Component.literal("Item: "+ tiers.get(0)));
                                Minecraft.getInstance().player.sendSystemMessage(
                                        Component.literal("Anvil: "+ tiers.get(1)));
                                Minecraft.getInstance().player.sendSystemMessage(
                                        Component.literal("Made: "+ tiers.get(2)));

                                ItemStack stack = menu.getSlot(0).getItem();

                                Forging forging = ForgingCapability.get(stack);

                                Level level = stack.getItem() == null ? null : net.minecraft.client.Minecraft.getInstance().level;
                                if (level == null) {
                                    return;
                                }

                                AnvilRecipe recipe = forging.getRecipe(level);
                                if (recipe == null) {
                                    return;
                                }

                                ForgeRule[] rules = recipe.getRules();

                                List<String> Process = RuleProcessor.searchProcess(forging.getWork(), forging.getWorkTarget(), rules);

                                List<ForgeStep> moves;

                                if (!Objects.equals(Process.get(0), "No need")) {
                                    moves = parseMoves(Process.get(0) + ", " + Process.get(1));
                                } else {
                                    moves = parseMoves(Process.get(1));
                                }
                                ForgeAutomation.start(moves);

                            } catch (Exception e) {
                                Minecraft.getInstance().player.sendSystemMessage(
                                        Component.literal("No material!"));
                            }

                        }
                    },

                    Component.literal("Autoforging")
            );

            forgeButton.setTooltip(Tooltip.create(Component.literal("Autoforging")));

            event.addListener(forgeButton);
        }
    }
    public static List<ForgeStep> parseMoves(String input) {

        List<ForgeStep> result = new ArrayList<>();

        String[] parts = input.split(", ");

        for (String part : parts) {

            String value = part.trim();

            switch (value) {

                case "+16":
                    result.add(ForgeStep.SHRINK);
                    break;

                case "+13":
                    result.add(ForgeStep.UPSET);
                    break;

                case "+7":
                    result.add(ForgeStep.BEND);
                    break;

                case "+2":
                    result.add(ForgeStep.PUNCH);
                    break;

                case "-15":
                    result.add(ForgeStep.DRAW);
                    break;

                case "-9":
                    result.add(ForgeStep.HIT_HARD);
                    break;

                case "-6":
                    result.add(ForgeStep.HIT_MEDIUM);
                    break;

                case "-3":
                    result.add(ForgeStep.HIT_LIGHT);
                    break;

                default:
                    System.out.println(
                            "No name: " + value
                    );
                    break;
            }
        }

        return result;
    }
    private static List<Integer> getInfo(AnvilContainer menu){
        try {
            ItemStack stack = menu.getSlot(0).getItem(); //main slot

            if (stack.isEmpty()) {
                return error();
            }

            Level level = stack.getItem() == null
                    ? null
                    : net.minecraft.client.Minecraft
                    .getInstance()
                    .level;

            if (level == null) {
                return error();
            }

            Forging forging =
                    ForgingCapability.get(stack);

            if (forging == null) {
                return error();
            }

            AnvilRecipe recipe =
                    forging.getRecipe(level);

            if (recipe == null) {
                return error();
            }
            ItemStack resultStack = recipe.getResultItem(level.registryAccess());
            ResourceLocation currentId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(resultStack.getItem());

            int made = ForgingCounter.getCount(currentId.toString());
            int itemTier = recipe.getMinTier();
            AnvilBlockEntity anvil = menu.getBlockEntity();
            int anvilTier = anvil.getTier();

            return List.of(itemTier, anvilTier, made);
        } catch (Exception e) {
            return error();
        }
    }
    private static List<Integer> error(){return List.of(-1,0,0);}
}