package dev.travelboy.createmillrace.book;

import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import org.cyclops.cyclopscore.infobook.IInfoBookRegistry;
import org.cyclops.cyclopscore.infobook.InfoBookRegistry;
import org.cyclops.cyclopscore.init.ModBase;
import org.cyclops.cyclopscore.proxy.ClientProxyComponent;
import org.cyclops.cyclopscore.proxy.CommonProxyComponent;
import org.cyclops.cyclopscore.proxy.IClientProxy;
import org.cyclops.cyclopscore.proxy.ICommonProxy;

/**
 * The Cyclops Core side of Create: Millrace, used only for The Millwright's Handbook: Cyclops Core's infobook belongs to
 * a "mod" object and loads the book's XML through that object's class, so the book needs one from this jar.
 */
public class HandbookMod extends ModBase<HandbookMod> {
	public static final String BOOK_PATH = "/data/" + CreateMillrace.MOD_ID + "/info/millwrights_handbook.xml";
	private static HandbookMod instance;

	/** Must be created while Create: Millrace is being constructed (Cyclops Core takes that mod's event bus). */
	public HandbookMod() {
		super(CreateMillrace.MOD_ID, i -> instance = i);
		getRegistryManager().addRegistry(IInfoBookRegistry.class, new InfoBookRegistry());
	}

	public static HandbookMod get() {
		return instance;
	}

	@Override
	protected void setup(FMLCommonSetupEvent event) {
		super.setup(event);
		getRegistryManager().getRegistry(IInfoBookRegistry.class).registerInfoBook(MillwrightsHandbook.get(), BOOK_PATH);
	}

	@Override
	protected void onRegisterCommands(RegisterCommandsEvent event) {
		// Create: Millrace has no commands
	}

	@Override
	protected IClientProxy constructClientProxy() {
		return new ClientProxyComponent(new CommonProxyComponent() {
			@Override
			public ModBase getMod() {
				return instance;
			}
		}) {
			@Override
			public ModBase getMod() {
				return instance;
			}
		};
	}

	@Override
	protected ICommonProxy constructCommonProxy() {
		return new CommonProxyComponent() {
			@Override
			public ModBase getMod() {
				return instance;
			}
		};
	}
}
