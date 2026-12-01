package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class Eag19NovaClickGuiScreen extends Screen {
   private static final int ACCENT = 0xFF55D8FF;
   private static final List<SoundSource> SOUND_SOURCES = List.of(
      SoundSource.MASTER,
      SoundSource.MUSIC,
      SoundSource.RECORDS,
      SoundSource.WEATHER,
      SoundSource.BLOCKS,
      SoundSource.HOSTILE,
      SoundSource.NEUTRAL,
      SoundSource.PLAYERS,
      SoundSource.AMBIENT,
      SoundSource.VOICE
   );
   private final Screen parent;
   private Category selectedCategory = Category.HUD;
   private List<ModuleToggle> modules;
   private int moduleScroll;

   public Eag19NovaClickGuiScreen(Screen parent) {
      super(Component.literal("Eag19 Nova"));
      this.parent = parent;
   }

   @Override
   protected void init() {
      Options options = this.minecraft.options;
      this.modules = this.selectedCategory == Category.MODULES
         ? List.of(
            new ModuleToggle(
               "FPS Optimizer",
               "Applies selected performance settings and restores them when disabled.",
               options.novaFpsOptimizer(),
               options::setNovaFpsOptimizerEnabled
            ),
            new ModuleToggle("Viewmodel", "Compact first-person hands and items.", options.novaViewmodel()),
            new ModuleToggle("Auto Respawn", "Respawns after the normal death-screen delay.", options.novaAutoRespawn()),
            new ModuleToggle("Totem Counter", "Counts your own totem activations.", options.novaTotemCounter()),
            new ModuleToggle("Bundle Peek", "Shows stored items in bundle tooltips.", options.novaBundlePeek()),
            new ModuleToggle("Shulker Peek", "Shows stored items in shulker tooltips.", options.novaShulkerPeek()),
            new ModuleToggle("Chat Timestamps", "Adds local time to incoming chat lines.", options.novaChatTimestamps()),
            new ModuleToggle("Low Fire", "Reduces the height of the burning overlay.", options.novaLowFire()),
            new ModuleToggle("Durability Tooltip", "Adds remaining durability to item tooltips.", options.novaDurabilityTooltip())
         )
         : List.of(
            new ModuleToggle("Keystrokes", "Movement + mouse buttons.", options.novaKeystrokes()),
            new ModuleToggle("FPS", "Displays the current frame rate.", options.novaFps()),
            new ModuleToggle("Coordinates", "Shows your block position.", options.novaCoordinates()),
            new ModuleToggle("World time", "Displays in-game time.", options.novaWorldTime()),
            new ModuleToggle("Direction", "Shows the way you are facing.", options.novaDirection()),
            new ModuleToggle("Speed", "Shows horizontal movement speed.", options.novaSpeed()),
            new ModuleToggle("Armor Durability", "Shows remaining durability across equipped armor.", options.novaArmorDurability()),
            new ModuleToggle("Day Counter", "Shows the current in-game day.", options.novaDayCounter()),
            new ModuleToggle("Health", "Displays your health and absorption.", options.novaHealthHud()),
            new ModuleToggle("Food Status", "Displays hunger and saturation.", options.novaFoodHud()),
            new ModuleToggle("Experience", "Displays your level and progress to the next level.", options.novaExperienceHud()),
            new ModuleToggle("Held Item", "Displays the selected item and stack count.", options.novaHeldItemHud()),
            new ModuleToggle("Held Durability", "Displays durability for your selected item.", options.novaHeldDurabilityHud()),
            new ModuleToggle("Effect Timers", "Displays your active effects and remaining time.", options.novaEffectsHud()),
            new ModuleToggle("Ping", "Displays your connection latency when available.", options.novaPingHud())
         );

      int panelY = this.panelY();
      int panelHeight = this.panelHeight();
      int gap = 4;
      int buttonWidth = Math.max(1, Math.min(96, (this.panelWidth() - 20 - gap * (Category.values().length - 1)) / Category.values().length));
      int tabsWidth = buttonWidth * Category.values().length + gap * (Category.values().length - 1);
      int tabX = this.width / 2 - tabsWidth / 2;
      for (Category category : Category.values()) {
         Button button = Button.builder(Component.literal(category.label), l_param0 -> {
            this.selectedCategory = category;
            this.moduleScroll = 0;
            this.rebuildWidgets();
         }).bounds(tabX, panelY + 38, buttonWidth, 20).build();
         button.active = category != this.selectedCategory;
         this.addRenderableWidget(button);
         tabX += buttonWidth + gap;
      }

      if (this.selectedCategory == Category.HUD || this.selectedCategory == Category.MODULES) {
         this.addModuleButtons(panelY);
      } else if (this.selectedCategory == Category.PERFORMANCE) {
         this.addPerformanceButtons(panelY, options);
      } else {
         OptionsList list = new OptionsList(this.minecraft, this.width, this.height, panelY + 70, panelY + panelHeight - 40, 25);
         this.addOptions(list, options);
         this.addRenderableWidget(list);
      }

      this.addRenderableWidget(
         Button.builder(Component.literal("Done"), l_param0 -> this.onClose())
            .bounds(this.width / 2 - 48, panelY + panelHeight - 30, 96, 20)
            .build()
      );
   }

   private void addModuleButtons(int panelY) {
      int cardWidth = Math.max(1, Math.min(196, (this.panelWidth() - 42) / 2));
      int gap = 10;
      int startX = this.width / 2 - cardWidth - gap / 2;
      int firstY = panelY + 82;
      int firstIndex = this.moduleScroll * 2;
      int endIndex = Math.min(this.modules.size(), firstIndex + this.visibleModuleRows() * 2);
      for (int i = firstIndex; i < endIndex; i++) {
         ModuleToggle module = this.modules.get(i);
         int column = i % 2;
         int row = i / 2 - this.moduleScroll;
         int x = startX + column * (cardWidth + gap);
         int y = firstY + row * 66;
         Button button = Button.builder(this.moduleLabel(module), l_param0 -> {
            boolean enabled = !module.enabled.get();
            if (module.onToggle == null) {
               module.enabled.set(enabled);
            } else {
               module.onToggle.accept(enabled);
            }
            this.minecraft.options.save();
            l_param0.setMessage(this.moduleLabel(module));
         }).bounds(x + 8, y + 9, cardWidth - 16, 20).build();
         this.addRenderableWidget(button);
      }
   }

   private int visibleModuleRows() {
      return Math.max(1, (this.panelHeight() - 130) / 66);
   }

   private int maxModuleScroll() {
      return Math.max(0, (this.modules.size() + 1) / 2 - this.visibleModuleRows());
   }

   private void addPerformanceButtons(int panelY, Options options) {
      List<PerformanceToggle> settings = List.of(
         new PerformanceToggle("Fast Graphics", options.novaFpsOptimizeGraphics()),
         new PerformanceToggle("Lower Render Distance", options.novaFpsOptimizeRenderDistance()),
         new PerformanceToggle("Lower Simulation Distance", options.novaFpsOptimizeSimulationDistance()),
         new PerformanceToggle("Disable Clouds", options.novaFpsOptimizeClouds()),
         new PerformanceToggle("Minimal Particles", options.novaFpsOptimizeParticles()),
         new PerformanceToggle("Disable Entity Shadows", options.novaFpsOptimizeShadows()),
         new PerformanceToggle("Disable Smooth Lighting", options.novaFpsOptimizeAmbientOcclusion())
      );
      int buttonWidth = Math.max(1, Math.min(300, (this.panelWidth() - 42) / 2));
      int gap = 10;
      int startX = this.width / 2 - buttonWidth - gap / 2;
      for (int i = 0; i < settings.size(); i++) {
         PerformanceToggle setting = settings.get(i);
         int column = i % 2;
         int row = i / 2;
         int x = startX + column * (buttonWidth + gap);
         int y = panelY + 82 + row * 32;
         Button button = Button.builder(this.performanceLabel(setting), clicked -> {
            setting.enabled.set(!setting.enabled.get());
            options.save();
            clicked.setMessage(this.performanceLabel(setting));
         }).bounds(x, y, buttonWidth, 24).build();
         this.addRenderableWidget(button);
      }
   }

   private Component performanceLabel(PerformanceToggle setting) {
      return Component.literal(setting.name + ": " + (setting.enabled.get() ? "ON" : "OFF"));
   }

   private void addOptions(OptionsList list, Options options) {
      switch (this.selectedCategory) {
         case VIDEO -> {
            list.addBig(options.graphicsMode());
            list.addBig(options.renderDistance());
            list.addBig(options.simulationDistance());
            list.addBig(options.framerateLimit());
            list.addBig(options.enableVsync());
            list.addBig(options.entityDistanceScaling());
            list.addBig(options.cloudStatus());
            list.addBig(options.ambientOcclusion());
            list.addBig(options.particles());
            list.addBig(options.mipmapLevels());
            list.addBig(options.biomeBlendRadius());
            list.addBig(options.entityShadows());
         }
         case CONTROLS -> {
            list.addBig(options.sensitivity());
            list.addBig(options.rawMouseInput());
            list.addBig(options.mouseWheelSensitivity());
            list.addBig(options.invertYMouse());
            list.addBig(options.autoJump());
            list.addBig(options.toggleCrouch());
            list.addBig(options.toggleSprint());
         }
         case VISUAL -> {
            list.addBig(options.gamma());
            list.addBig(options.fov());
            list.addBig(options.mainHand());
            list.addBig(options.hideLightningFlash());
            list.addBig(options.screenEffectScale());
            list.addBig(options.fovEffectScale());
            list.addBig(options.darknessEffectScale());
            list.addBig(options.glintSpeed());
            list.addBig(options.glintStrength());
            list.addBig(options.damageTiltStrength());
            list.addBig(options.highContrast());
         }
         case CHAT -> {
            list.addBig(options.chatVisibility());
            list.addBig(options.chatOpacity());
            list.addBig(options.chatScale());
            list.addBig(options.chatWidth());
            list.addBig(options.chatHeightFocused());
            list.addBig(options.chatHeightUnfocused());
            list.addBig(options.chatLineSpacing());
            list.addBig(options.textBackgroundOpacity());
            list.addBig(options.chatDelay());
            list.addBig(options.notificationDisplayTime());
         }
         case AUDIO -> {
            for (SoundSource source : SOUND_SOURCES) {
               list.addBig(options.getSoundSourceOptionInstance(source));
            }

            list.addBig(options.showSubtitles());
            list.addBig(options.directionalAudio());
            list.addBig(options.soundDevice());
         }
         case HUD, MODULES, PERFORMANCE -> {
         }
      }
   }

   private Component moduleLabel(ModuleToggle module) {
      return Component.literal((module.enabled.get() ? "[ON]  " : "[OFF] ") + module.name);
   }

   private int panelX() {
      return (this.width - this.panelWidth()) / 2;
   }

   private int panelY() {
      return Math.max(8, (this.height - this.panelHeight()) / 2);
   }

   private int panelWidth() {
      return Math.max(1, Math.min(780, this.width - 20));
   }

   private int panelHeight() {
      return Math.max(1, Math.min(500, this.height - 20));
   }

   @Override
   public void renderBackground(PoseStack poseStack) {
      super.renderBackground(poseStack);
      GuiComponent.fill(poseStack, 0, 0, this.width, this.height, 0x99050910);
   }

   @Override
   public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(poseStack);
      int panelX = this.panelX();
      int panelY = this.panelY();
      int panelWidth = this.panelWidth();
      int panelHeight = this.panelHeight();
      GuiComponent.fill(poseStack, panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF00B1018);
      GuiComponent.fill(poseStack, panelX, panelY, panelX + panelWidth, panelY + 2, ACCENT);
      GuiComponent.fill(poseStack, panelX + 1, panelY + 63, panelX + panelWidth - 1, panelY + 64, 0xFF27313F);
      this.font.drawShadow(poseStack, "EAG19 NOVA", panelX + 16, panelY + 12, ACCENT);
      this.font.drawShadow(poseStack, "CLIENT CONTROL CENTER", panelX + 16, panelY + 25, 0xFF9AA8B8);

      if (this.selectedCategory == Category.PERFORMANCE) {
         this.font.drawShadow(poseStack, "Selected changes are applied while the FPS Optimizer is enabled.", panelX + 16, panelY + 70, 0xFF9AA8B8);
      }

      if (this.selectedCategory == Category.HUD || this.selectedCategory == Category.MODULES) {
         this.renderModuleCards(poseStack, panelY, panelWidth);
      }

      super.render(poseStack, mouseX, mouseY, partialTick);
   }

   private void renderModuleCards(PoseStack poseStack, int panelY, int panelWidth) {
      int cardWidth = Math.max(1, Math.min(196, (panelWidth - 42) / 2));
      int gap = 10;
      int startX = this.width / 2 - cardWidth - gap / 2;
      int firstY = panelY + 82;
      int firstIndex = this.moduleScroll * 2;
      int endIndex = Math.min(this.modules.size(), firstIndex + this.visibleModuleRows() * 2);
      for (int i = firstIndex; i < endIndex; i++) {
         ModuleToggle module = this.modules.get(i);
         int column = i % 2;
         int row = i / 2 - this.moduleScroll;
         int x = startX + column * (cardWidth + gap);
         int y = firstY + row * 66;
         GuiComponent.fill(poseStack, x, y, x + cardWidth, y + 58, 0xFF131B27);
         GuiComponent.fill(poseStack, x, y, x + 2, y + 58, module.enabled.get() ? ACCENT : 0xFF354052);
         this.font.drawShadow(poseStack, module.description, x + 9, y + 37, 0xFF9AA8B8);
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if ((this.selectedCategory == Category.HUD || this.selectedCategory == Category.MODULES)
         && delta != 0.0
         && this.moduleScroll != Mth.clamp(this.moduleScroll + (delta > 0.0 ? -1 : 1), 0, this.maxModuleScroll())) {
         this.moduleScroll = Mth.clamp(this.moduleScroll + (delta > 0.0 ? -1 : 1), 0, this.maxModuleScroll());
         this.rebuildWidgets();
         return true;
      }

      return super.mouseScrolled(mouseX, mouseY, delta);
   }

   @Override
   public void onClose() {
      this.minecraft.options.save();
      this.minecraft.setScreen(this.parent);
   }

   @Override
   public boolean isPauseScreen() {
      return true;
   }

   private enum Category {
      HUD("HUD"),
      MODULES("MODULES"),
      VIDEO("VIDEO"),
      PERFORMANCE("PERF"),
      CONTROLS("CONTROLS"),
      VISUAL("VISUAL"),
      CHAT("CHAT"),
      AUDIO("AUDIO");

      private final String label;

      Category(String label) {
         this.label = label;
      }
   }

   private record ModuleToggle(String name, String description, OptionInstance<Boolean> enabled, Consumer<Boolean> onToggle) {
      private ModuleToggle(String name, String description, OptionInstance<Boolean> enabled) {
         this(name, description, enabled, null);
      }
   }

   private record PerformanceToggle(String name, OptionInstance<Boolean> enabled) {
   }
}
