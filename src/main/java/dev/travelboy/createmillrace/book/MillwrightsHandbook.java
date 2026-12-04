package dev.travelboy.createmillrace.book;

import org.cyclops.cyclopscore.infobook.InfoBook;

/** The Millwright's Handbook: Create: Millrace's in-game guide, shown with Cyclops Core's infobook. */
public class MillwrightsHandbook extends InfoBook {
	private static MillwrightsHandbook instance;

	private MillwrightsHandbook() {
		super(HandbookMod.get(), 2, "https://github.com/Travelboy22");
	}

	public static synchronized MillwrightsHandbook get() {
		if (instance == null)
			instance = new MillwrightsHandbook();
		return instance;
	}
}
