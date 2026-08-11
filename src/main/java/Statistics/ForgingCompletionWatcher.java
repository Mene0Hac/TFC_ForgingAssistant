package Statistics;

import net.dries007.tfc.client.screen.AnvilScreen;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.common.container.AnvilContainer;
import net.dries007.tfc.common.recipes.AnvilRecipe;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class ForgingCompletionWatcher {

    private static ResourceLocation expectedResultId = null;

    private static boolean forgingWasStarted = false;

    private static boolean recorded = false;


    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            reset();
            return;
        }

        if (!(mc.screen instanceof AnvilScreen)) {
            reset();
            return;
        }

        if (!(mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen)) {
            return;
        }

        if (!(screen.getMenu() instanceof AnvilContainer menu)) {
            return;
        }

        ItemStack stack = menu.getSlot(0).getItem();

        if (stack.isEmpty()) {
            return;
        }

        Level level = mc.level;

        Forging forging =
                ForgingCapability.get(stack);


        if (forging != null) {

            AnvilRecipe recipe =
                    forging.getRecipe(level);

            if (recipe != null && forging.getSteps().any()) {

                ItemStack result =
                        recipe.getResultItem(
                                level.registryAccess()
                        );

                if (!result.isEmpty()) {

                    expectedResultId =
                            net.minecraft.core.registries.BuiltInRegistries.ITEM
                                    .getKey(result.getItem());

                    forgingWasStarted = true;
                    recorded = false;
                }
            }
        }

        if (forgingWasStarted
                && !recorded
                && expectedResultId != null) {

            ResourceLocation currentId =
                    net.minecraft.core.registries.BuiltInRegistries.ITEM
                            .getKey(stack.getItem());

            if (expectedResultId.equals(currentId)) { //successful forging

                ForgingCounter.recordForging(
                        currentId.toString()
                );

                recorded = true;

                System.out.println(
                        "[TFC Assistant] Successful forging: "
                                + currentId
                );
            }
        }
    }


    private static void reset() {

        expectedResultId = null;
        forgingWasStarted = false;
        recorded = false;
    }
}