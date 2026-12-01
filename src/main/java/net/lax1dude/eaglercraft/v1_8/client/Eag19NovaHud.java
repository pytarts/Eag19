package net.lax1dude.eaglercraft.v1_8.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Eag19NovaHud {
   private static final int ACCENT = 0xFF55D8FF;
   private static final String[] DIRECTIONS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

   private Eag19NovaHud() {
   }

   public static void render(Minecraft minecraft, PoseStack poseStack, int screenWidth, int screenHeight) {
      LocalPlayer player = minecraft.player;
      if (player == null || minecraft.level == null) {
         return;
      }

      int y = 8;
      if (minecraft.options.novaFps().get()) {
         y = drawInfo(poseStack, minecraft, "FPS", Integer.toString(minecraft.getFps()), y);
      }

      if (minecraft.options.novaCoordinates().get()) {
         BlockPos position = player.blockPosition();
         y = drawInfo(poseStack, minecraft, "XYZ", position.getX() + "  " + position.getY() + "  " + position.getZ(), y);
      }

      if (minecraft.options.novaWorldTime().get()) {
         long time = Math.floorMod(minecraft.level.getDayTime(), 24000L);
         time = (time + 6000L) % 24000L;
         int hour = (int)(time / 1000L);
         int minute = (int)(time % 1000L * 60L / 1000L);
         y = drawInfo(poseStack, minecraft, "WORLD", twoDigits(hour) + ":" + twoDigits(minute), y);
      }

      if (minecraft.options.novaDirection().get()) {
         int index = Math.floorMod((int)Math.floor(player.getYRot() / 45.0F + 0.5F), DIRECTIONS.length);
         y = drawInfo(poseStack, minecraft, "FACING", DIRECTIONS[index], y);
      }

      if (minecraft.options.novaSpeed().get()) {
         Vec3 velocity = player.getDeltaMovement();
         double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
         y = drawInfo(poseStack, minecraft, "SPEED", Math.round(speed * 100.0) / 100.0 + " m/s", y);
      }

      if (minecraft.options.novaArmorDurability().get()) {
         int remaining = 0;
         int maximum = 0;
         for (net.minecraft.world.item.ItemStack stack : player.getArmorSlots()) {
            if (stack.isDamageableItem()) {
               remaining += stack.getMaxDamage() - stack.getDamageValue();
               maximum += stack.getMaxDamage();
            }
         }

         if (maximum > 0) {
            y = drawInfo(poseStack, minecraft, "ARMOR", remaining * 100 / maximum + "%", y);
         }
      }

      if (minecraft.options.novaDayCounter().get()) {
         long day = Math.floorDiv(minecraft.level.getDayTime(), 24000L) + 1L;
         y = drawInfo(poseStack, minecraft, "DAY", Long.toString(day), y);
      }

      if (minecraft.options.novaHealthHud().get()) {
         String health = Math.round(player.getHealth() * 10.0F) / 10.0F + "/" + Math.round(player.getMaxHealth() * 10.0F) / 10.0F;
         if (player.getAbsorptionAmount() > 0.0F) {
            health += " + " + Math.round(player.getAbsorptionAmount() * 10.0F) / 10.0F;
         }
         y = drawInfo(poseStack, minecraft, "HEALTH", health, y);
      }

      if (minecraft.options.novaFoodHud().get()) {
         y = drawInfo(
            poseStack,
            minecraft,
            "FOOD",
            player.getFoodData().getFoodLevel() + "/20  SAT " + Math.round(player.getFoodData().getSaturationLevel() * 10.0F) / 10.0F,
            y
         );
      }

      if (minecraft.options.novaExperienceHud().get()) {
         y = drawInfo(poseStack, minecraft, "XP", player.experienceLevel + "  " + (int)(player.experienceProgress * 100.0F) + "%", y);
      }

      if (minecraft.options.novaHeldItemHud().get()) {
         ItemStack heldItem = player.getMainHandItem();
         if (!heldItem.isEmpty()) {
            y = drawInfo(poseStack, minecraft, "ITEM", heldItem.getDisplayName().getString() + " x" + heldItem.getCount(), y);
         }
      }

      if (minecraft.options.novaHeldDurabilityHud().get()) {
         ItemStack heldItem = player.getMainHandItem();
         if (heldItem.isDamageableItem()) {
            int remaining = heldItem.getMaxDamage() - heldItem.getDamageValue();
            y = drawInfo(poseStack, minecraft, "ITEM DURABILITY", remaining + "/" + heldItem.getMaxDamage(), y);
         }
      }

      if (minecraft.options.novaEffectsHud().get()) {
         int shown = 0;
         for (MobEffectInstance effect : player.getActiveEffects()) {
            if (shown == 4) {
               break;
            }

            String duration = effect.isInfiniteDuration() ? "INF" : MobEffectUtil.formatDuration(effect, 1.0F).getString();
            y = drawInfo(poseStack, minecraft, "EFFECT", effect.getEffect().getDisplayName().getString() + " " + duration, y);
            shown++;
         }
         if (shown == 0) {
            y = drawInfo(poseStack, minecraft, "EFFECTS", "none", y);
         }
      }

      if (minecraft.options.novaPingHud().get()) {
         net.minecraft.client.multiplayer.PlayerInfo info = player.connection.getPlayerInfo(player.getUUID());
         if (info != null) {
            y = drawInfo(poseStack, minecraft, "PING", info.getLatency() + " ms", y);
         }
      }

      if (minecraft.options.novaTotemCounter().get()) {
         y = drawInfo(poseStack, minecraft, "TOTEMS", Integer.toString(player.connection.getNovaTotemPops()), y);
      }

      if (minecraft.options.novaKeystrokes().get()) {
         drawKeystrokes(poseStack, minecraft, screenWidth, screenHeight);
      }
   }

   private static int drawInfo(PoseStack poseStack, Minecraft minecraft, String label, String value, int y) {
      String text = label + "  " + value;
      int width = minecraft.font.width(text) + 14;
      GuiComponent.fill(poseStack, 8, y, 8 + width, y + 14, 0xCC0B1018);
      GuiComponent.fill(poseStack, 8, y, 10, y + 14, ACCENT);
      minecraft.font.drawShadow(poseStack, text, 14, y + 3, 0xFFF4F7FA);
      return y + 17;
   }

   private static void drawKeystrokes(PoseStack poseStack, Minecraft minecraft, int screenWidth, int screenHeight) {
      int width = 96;
      int height = 112;
      int x = screenWidth - width - 8;
      int y = screenHeight - height - 8;
      GuiComponent.fill(poseStack, x, y, x + width, y + height, 0xCC0B1018);
      GuiComponent.fill(poseStack, x, y, x + width, y + 2, ACCENT);
      minecraft.font.drawShadow(poseStack, "KEYSTROKES", x + 7, y + 7, 0xFF9AA8B8);

      int keyWidth = 24;
      int keyHeight = 18;
      int gap = 3;
      int keysX = x + (width - keyWidth) / 2;
      int keysY = y + 22;
      drawKey(poseStack, minecraft, keysX, keysY, keyWidth, keyHeight, "W", minecraft.options.keyUp.isDown());
      drawKey(poseStack, minecraft, keysX - keyWidth - gap, keysY + keyHeight + gap, keyWidth, keyHeight, "A", minecraft.options.keyLeft.isDown());
      drawKey(poseStack, minecraft, keysX, keysY + keyHeight + gap, keyWidth, keyHeight, "S", minecraft.options.keyDown.isDown());
      drawKey(poseStack, minecraft, keysX + keyWidth + gap, keysY + keyHeight + gap, keyWidth, keyHeight, "D", minecraft.options.keyRight.isDown());

      int bottomY = keysY + (keyHeight + gap) * 2;
      drawKey(poseStack, minecraft, x + 9, bottomY, 37, keyHeight, "LMB", minecraft.options.keyAttack.isDown());
      drawKey(poseStack, minecraft, x + 50, bottomY, 37, keyHeight, "RMB", minecraft.options.keyUse.isDown());
      drawKey(poseStack, minecraft, x + 9, bottomY + keyHeight + gap, 37, keyHeight, "SHIFT", minecraft.options.keyShift.isDown());
      drawKey(poseStack, minecraft, x + 50, bottomY + keyHeight + gap, 37, keyHeight, "JUMP", minecraft.options.keyJump.isDown());
   }

   private static void drawKey(PoseStack poseStack, Minecraft minecraft, int x, int y, int width, int height, String label, boolean pressed) {
      GuiComponent.fill(poseStack, x, y, x + width, y + height, pressed ? 0xFF176B83 : 0xFF1A2431);
      GuiComponent.fill(poseStack, x, y, x + width, y + 1, pressed ? 0xFF9BEAFF : 0xFF344152);
      int textX = x + (width - minecraft.font.width(label)) / 2;
      minecraft.font.drawShadow(poseStack, label, textX, y + (height - 8) / 2, 0xFFF4F7FA);
   }

   private static String twoDigits(int value) {
      return value < 10 ? "0" + value : Integer.toString(value);
   }
}
