package dev.baranhan.viltrumitecore.client.gui;

import dev.baranhan.viltrumitecore.client.hero.HeroHeadPreviews;
import dev.baranhan.viltrumitecore.hero.HeroId;
import dev.baranhan.viltrumitecore.network.CoreMessages;
import dev.baranhan.viltrumitecore.network.packet.HeroChoiceC2SPacket;
import dev.baranhan.viltrumitecore.network.packet.RaceChoiceC2SPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class RaceSelectionScreen extends Screen {
   private static final ResourceLocation HOMELANDER_SKIN = new ResourceLocation("viltrumitecore", "textures/entity/hero/homelander.png");
   private static final ResourceLocation REGULUS_SKIN = new ResourceLocation("viltrumitecore", "textures/entity/hero/regulus.png");
   private static final ResourceLocation IRON_MAN_SKIN = new ResourceLocation("viltrumitecore", "textures/entity/hero/ironman.png");
   private static final ResourceLocation DIO_SKIN = new ResourceLocation("viltrumitecore", "textures/entity/hero/dio.png");
   /** Every hero Od Lagna can grant, in wish order ({@link HeroChoices}). */
   private boolean submitted;
   private final HeroId[] heroes = HeroChoices.heroes().toArray(new HeroId[0]);
   private HeroChoiceLayout.Layout layout = HeroChoiceLayout.of(0, 0, this.heroes.length);

   public RaceSelectionScreen() {
      super(Component.translatable("gui.viltrumitecore.race_selection.title"));
   }

   protected void init() {
      // One centred row when it fits, wrapped rows on narrow GUI scales (HeroChoiceLayout).
      this.layout = HeroChoiceLayout.of(this.width, this.height, this.heroes.length);
      for (int index = 0; index < this.heroes.length; index++) {
         HeroId hero = this.heroes[index];
         HeroChoiceLayout.Cell cell = this.layout.heroes().get(index);
         this.addRenderableWidget(Button.builder(Component.translatable(HeroChoices.labelKey(hero)), button -> {
            this.sendHeroChoice(hero);
            this.onClose();
         }).bounds(cell.x(), cell.y(), HeroChoiceLayout.BUTTON_W, HeroChoiceLayout.BUTTON_H).build());
      }
      this.addRenderableWidget(Button.builder(Component.translatable("gui.viltrumitecore.race_selection.remain_human"), button -> {
         this.sendHeroChoice(HeroId.HUMAN);
         this.onClose();
      }).bounds(this.layout.humanX(), this.layout.humanY(), HeroChoiceLayout.BUTTON_W, HeroChoiceLayout.BUTTON_H).build());
   }

   private void sendLegacyChoice(boolean choseViltrumite) {
      CoreMessages.sendToServer(new RaceChoiceC2SPacket(choseViltrumite));
   }

   private void sendHeroChoice(HeroId id) {
      this.submitted = true;
      CoreMessages.sendToServer(new HeroChoiceC2SPacket(id.key()));
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(guiGraphics);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.drawCenteredString(this.font, Component.translatable("gui.viltrumitecore.race_selection.question"), this.width / 2, this.layout.questionY(), 16777215);

      // Head previews above each hero button (HeroHeadPreviews: registered 3D heads, else the flat skin face).
      for (int index = 0; index < this.heroes.length; index++) {
         HeroChoiceLayout.Cell cell = this.layout.heroes().get(index);
         HeroHeadPreviews.draw(this.heroes[index], guiGraphics, cell.headX(), cell.headY(), cell.head(), partialTick, skin(this.heroes[index]));
      }
   }

   private static ResourceLocation skin(HeroId hero) {
      return switch (hero) {
         case HOMELANDER -> HOMELANDER_SKIN;
         case REGULUS -> REGULUS_SKIN;
         case IRON_MAN -> IRON_MAN_SKIN;
         case DIO -> DIO_SKIN;
         default -> net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin();
      };
   }

   public boolean shouldCloseOnEsc() {
      return true;
   }

   @Override
   public void onClose() {
      if (!this.submitted) {
         this.submitted = true;
         CoreMessages.sendToServer(new HeroChoiceC2SPacket(HeroChoiceC2SPacket.CANCEL));
      }
      super.onClose();
   }

   public boolean isPauseScreen() {
      return false;
   }
}
