package dev.baranhan.viltrumitecore.client.gui.config;

import dev.baranhan.viltrumitecore.config.ViltrumitePostProcessingConfig;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PostProcessConfigScreen extends Screen {
   private final Screen parent;
   private PostProcessConfigScreen.ConfigListWidget listWidget;
   private EditBox punchShakeField;
   private EditBox punchEffectField;
   private EditBox lockVignetteField;
   private EditBox flashField;
   private Component error;

   public PostProcessConfigScreen(Screen parent) {
      super(Component.translatable("gui.viltrumitecore.config.post_process.title"));
      this.parent = parent;
   }

   protected void init() {
      super.init();
      this.listWidget = new PostProcessConfigScreen.ConfigListWidget(this.minecraft, this.width, this.height, 40, this.height - 40, 44);
      this.addRenderableWidget(this.listWidget);
      this.punchShakeField = new EditBox(this.font, 0, 0, 200, 20, Component.literal(""));
      this.punchShakeField.setValue(String.valueOf(ViltrumitePostProcessingConfig.INSTANCE.punchShakeMultiplier));
      this.punchShakeField.setFilter(s -> s.isEmpty() || s.matches("-?\\d*\\.?\\d*"));
      this.listWidget
         .addEntry(new PostProcessConfigScreen.TextFieldEntry(Component.translatable("gui.viltrumitecore.config.post_process.punch_shake"), this.punchShakeField));
      this.punchEffectField = new EditBox(this.font, 0, 0, 200, 20, Component.literal(""));
      this.punchEffectField.setValue(String.valueOf(ViltrumitePostProcessingConfig.INSTANCE.punchEffectMultiplier));
      this.punchEffectField.setFilter(s -> s.isEmpty() || s.matches("-?\\d*\\.?\\d*"));
      this.listWidget
         .addEntry(
            new PostProcessConfigScreen.TextFieldEntry(Component.translatable("gui.viltrumitecore.config.post_process.punch_effect"), this.punchEffectField)
         );
      this.lockVignetteField = new EditBox(this.font, 0, 0, 200, 20, Component.literal(""));
      this.lockVignetteField.setValue(String.valueOf(ViltrumitePostProcessingConfig.INSTANCE.lockVignetteMultiplier));
      this.lockVignetteField.setFilter(s -> s.isEmpty() || s.matches("-?\\d*\\.?\\d*"));
      this.listWidget
         .addEntry(
            new PostProcessConfigScreen.TextFieldEntry(Component.translatable("gui.viltrumitecore.config.post_process.lock_vignette"), this.lockVignetteField)
         );
      this.flashField = new EditBox(this.font, 0, 0, 200, 20, Component.translatable("gui.viltrumitecore.config.post_process.flash"));
      this.flashField.setValue(String.valueOf(ViltrumitePostProcessingConfig.INSTANCE.flashMultiplier));
      this.flashField.setFilter(v -> v.isEmpty() || v.matches("-?\\d*\\.?\\d*"));
      this.listWidget.addEntry(new TextFieldEntry(Component.translatable("gui.viltrumitecore.config.post_process.flash"), this.flashField));
      this.addRenderableWidget(Button.builder(Component.translatable("gui.viltrumitecore.config.generic.save_back"), button -> save())
         .bounds(this.width / 2 - 100, this.height - 30, 200, 20).build());
   }

   /** Finite non-negative multiplier; flash is limited to 0..1. */
   static float parseMultiplier(String value, boolean flash) {
      float parsed = Float.parseFloat(value);
      if (!Float.isFinite(parsed) || parsed < 0 || flash && parsed > 1) throw new NumberFormatException(value);
      return parsed;
   }

   private void save() {
      EditBox[] fields = {this.punchShakeField, this.punchEffectField, this.lockVignetteField, this.flashField};
      float[] values = new float[fields.length];
      boolean valid = true;
      for (int i = 0; i < fields.length; i++) {
         try {
            values[i] = parseMultiplier(fields[i].getValue(), i == 3);
            fields[i].setTextColor(0xE0E0E0);
         } catch (NumberFormatException invalid) {
            fields[i].setTextColor(0xFF6060);
            valid = false;
         }
      }
      if (!valid) {
         this.error = Component.translatable("gui.viltrumitecore.config.post_process.invalid");
         return;
      }
      ViltrumitePostProcessingConfig candidate = new ViltrumitePostProcessingConfig();
      candidate.reinhardWorldCutShake = ViltrumitePostProcessingConfig.INSTANCE.reinhardWorldCutShake;
      candidate.punchShakeMultiplier = values[0];
      candidate.punchEffectMultiplier = values[1];
      candidate.lockVignetteMultiplier = values[2];
      candidate.flashMultiplier = values[3];
      if (!ViltrumitePostProcessingConfig.saveAndApply(candidate)) {
         this.error = Component.translatable("gui.viltrumitecore.config.post_process.save_failed");
         return;
      }
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(guiGraphics);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
      if (this.error != null) guiGraphics.drawCenteredString(this.font, this.error, this.width / 2, 28, 0xFF6060);
   }

   private abstract class ConfigListEntry extends Entry<PostProcessConfigScreen.ConfigListEntry> {
   }

   private class ConfigListWidget extends ContainerObjectSelectionList<PostProcessConfigScreen.ConfigListEntry> {
      public ConfigListWidget(Minecraft client, int width, int height, int top, int bottom, int itemHeight) {
         super(client, width, height, top, bottom, itemHeight);
      }

      public int getRowWidth() {
         return 200;
      }

      protected int getScrollbarPosition() {
         return this.width / 2 + 115;
      }

      public int addEntry(PostProcessConfigScreen.ConfigListEntry entry) {
         return super.addEntry(entry);
      }
   }

   private class TextFieldEntry extends PostProcessConfigScreen.ConfigListEntry {
      private final Component label;
      private final EditBox textField;

      public TextFieldEntry(Component label, EditBox textField) {
         this.label = label;
         this.textField = textField;
      }

      public void render(
         GuiGraphics guiGraphics, int index, int top, int left, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float partialTick
      ) {
         guiGraphics.drawString(PostProcessConfigScreen.this.font, this.label, left, top + 4, 10526880, true);
         this.textField.setX(left);
         this.textField.setY(top + 18);
         this.textField.render(guiGraphics, mouseX, mouseY, partialTick);
      }

      public List<? extends GuiEventListener> children() {
         return Collections.singletonList(this.textField);
      }

      public List<? extends NarratableEntry> narratables() {
         return Collections.singletonList(this.textField);
      }
   }
}
