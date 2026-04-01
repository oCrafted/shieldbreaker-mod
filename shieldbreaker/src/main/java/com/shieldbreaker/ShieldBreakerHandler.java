package com.shieldbreaker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * Core logic for Shield Breaker mod.
 *
 * When the local player is looking at a player who is actively blocking with a shield:
 *  1. Swap the hotbar slot to the first axe found.
 *  2. Simulate two left-click attacks (double-click) to disable the shield.
 *
 * "Double-click" here means two attack actions sent in rapid succession. In vanilla,
 * landing two axe hits on a blocking player disables their shield for 5 seconds.
 */
public class ShieldBreakerHandler {

    // Minimum ms between the two simulated attacks to avoid server-side spam rejection
    private static final long ATTACK_DELAY_MS = 50;

    // Cooldown so we don't fire again immediately after a successful trigger
    private static final long TRIGGER_COOLDOWN_MS = 2000;

    private static long lastTriggerTime = 0;
    private static boolean pendingSecondAttack = false;
    private static long secondAttackTime = 0;
    private static int savedSlot = -1;

    /**
     * Called every client tick from the mixin.
     */
    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        long now = System.currentTimeMillis();

        // Fire the queued second attack if it's time
        if (pendingSecondAttack && now >= secondAttackTime) {
            pendingSecondAttack = false;
            PlayerEntity target = getTargetShieldBlocker(client);
            if (target != null) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(Hand.MAIN_HAND);
            }
            return;
        }

        // Main trigger: check cooldown
        if (now - lastTriggerTime < TRIGGER_COOLDOWN_MS) return;

        PlayerEntity target = getTargetShieldBlocker(client);
        if (target == null) return;

        // Find an axe in the hotbar
        int axeSlot = findAxeInHotbar(client.player);
        if (axeSlot == -1) return; // No axe available, do nothing

        // Save current slot, swap to axe
        savedSlot = client.player.getInventory().selectedSlot;
        client.player.getInventory().selectedSlot = axeSlot;

        // First attack
        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);

        // Schedule second attack
        pendingSecondAttack = true;
        secondAttackTime = now + ATTACK_DELAY_MS;

        lastTriggerTime = now;
    }

    /**
     * Returns the PlayerEntity the local player is currently looking at if they are
     * actively blocking with a shield, otherwise null.
     */
    private static PlayerEntity getTargetShieldBlocker(MinecraftClient client) {
        if (client.targetedEntity instanceof PlayerEntity target) {
            // isBlocking() returns true when the player is actively using a shield
            if (target.isBlocking()) {
                return target;
            }
        }
        return null;
    }

    /**
     * Finds the first axe slot in the hotbar (slots 0-8).
     * Returns -1 if no axe is found.
     */
    private static int findAxeInHotbar(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.getItem() instanceof AxeItem) {
                return i;
            }
        }
        return -1;
    }
}
