package fr.estecka.variantscit;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import fr.estecka.variantscit.reload.ModuleLoader;
import fr.estecka.variantscit.util.logging.ConsoleLogger;
import fr.estecka.variantscit.commands.AssetGenCommands;
import fr.estecka.variantscit.commands.ModuleTreeCommands;
import fr.estecka.variantscit.hooks.EquippableCache;
import fr.estecka.variantscit.itemdata.itemstateproperties.AComponentDataItemstateProperty;
import fr.estecka.variantscit.itemdata.itemstateproperties.PreconditionItemstateProperty;
import fr.estecka.variantscit.commands.ModuleCommands;


public class VariantsCitMod
implements ClientModInitializer
{
	static public final String MODID = "variants-cit";
	public static final ConsoleLogger LOGGER = new ConsoleLogger(MODID);

	static public final EquippableCache EQUIPABLES = new EquippableCache();
	static private ModuleRepository MODULES = new ModuleRepository();

	static public Identifier Identifier(String path){
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	static public ModuleRepository GetModules(){
		return MODULES;
	}

	@Override
	public void onInitializeClient(){
		ModuleCommands.Register();
		AssetGenCommands.Register();
		ModuleTreeCommands.Register();
		VCitRegistries.RegisterAll();
		AComponentDataItemstateProperty.Register();
		PreconditionItemstateProperty.Register();
	}

	static public void OnResourceReload(ModuleLoader.Result result){
		EQUIPABLES.Clear();
		MODULES = new ModuleRepository(result);
	}

}
