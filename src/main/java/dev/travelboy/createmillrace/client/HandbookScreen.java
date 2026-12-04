package dev.travelboy.createmillrace.client;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.book.HandbookMenu;
import dev.travelboy.createmillrace.book.MillwrightsHandbook;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;

/** The open Millwright's Handbook: two pages side by side, drawn by Cyclops Core's infobook. */
public class HandbookScreen extends ScreenInfoBook<HandbookMenu> {
	public HandbookScreen(HandbookMenu menu, Inventory inv, Component title) {
		super(menu, inv, title, MillwrightsHandbook.get());
	}

	@Override protected int getGuiWidth() { return 283; }
	@Override protected int getGuiHeight() { return 180; }
	@Override protected int getPageWidth() { return 142; }
	@Override protected int getPageYOffset() { return 9; }
	@Override protected int getFootnoteOffsetX() { return -2; }
	@Override protected int getFootnoteOffsetY() { return -8; }
	@Override protected int getPrevNextOffsetY() { return 7; }
	@Override protected int getPrevNextOffsetX() { return 16; }
	@Override protected int getOffsetXForPageBase(int page) { return page == 0 ? 20 : 10; }

	@Override
	public int getTitleColor() {
		return 0x5A371C; // millwright brown
	}

	@Override
	public void playPageFlipSound(SoundManager sounds) {
		sounds.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
	}

	@Override
	public void playPagesFlipSound(SoundManager sounds) {
		sounds.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.9F));
	}

	@Override
	protected ResourceLocation constructGuiTexture() {
		return CreateMillrace.id("textures/gui/millwrights_handbook.png");
	}
}
