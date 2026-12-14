package com.msgmod;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class MsgMod implements ClientModInitializer {

    public static boolean enabled = false;

    private static LiteralArgumentBuilder<FabricClientCommandSource> sub(String name, boolean value) {
        return ClientCommandManager.literal(name).executes(ctx -> {
            enabled = value;
            ctx.getSource().sendFeedback(Text.literal(
                    value ? "§aBalta modu AÇIK" : "§cBalta modu KAPALI"));
            return 1;
        });
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("msg")
                        .then(sub("aç", true))
                        .then(sub("ac", true))
                        .then(sub("kapa", false))));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient || !enabled) return ActionResult.PASS;

            if (entity instanceof PlayerEntity target && target.isBlocking()) {
                if (player.getMainHandStack().getItem() instanceof AxeItem) {
                    return ActionResult.PASS;
                }
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = player.getInventory().getStack(i);
                    if (stack.getItem() instanceof AxeItem) {
                        player.getInventory().selectedSlot = i;
                        break;
                    }
                }
            }
            return ActionResult.PASS;
        });
    }
}
