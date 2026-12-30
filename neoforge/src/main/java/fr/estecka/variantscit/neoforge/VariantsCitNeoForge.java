package fr.estecka.variantscit.neoforge;

import java.nio.file.Path;
import java.util.Optional;
import fr.estecka.variantscit.VariantsCitMod;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(VariantsCitNeoForge.FORGE_MODID)
public final class VariantsCitNeoForge
extends VariantsCitMod
{
	static public final String FORGE_MODID = "variantscit";

	public VariantsCitNeoForge() {
		VariantsCitMod.initialize(this);
	}
	
	@Override
	public void LetYourNameBeKnownToAll() {
		VariantsCitMod.LOGGER.error("I AM NEOFORGE");
	}

	@Override
	public Optional<Path> GetFile(String pathName) {
		Path path = ModList.get()
			.getModFileById(FORGE_MODID)
			.getFile()
			.findResource(pathName)
			;

		// FIXME: crashes
		// if (path.toFile().exists())
			return Optional.of(path);
		// else
			// return Optional.empty();
	}
}
