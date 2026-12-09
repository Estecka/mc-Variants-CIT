package fr.estecka.variantscit.modules.cache;

import java.util.List;
import fr.estecka.variantscit.commands.CommandLogger;
import fr.estecka.variantscit.commands.WalktroughLogger;
import fr.estecka.variantscit.itemdata.cache.CacheKeySet;
import fr.estecka.variantscit.itemdata.cache.WeakPropertyCache;
import fr.estecka.variantscit.modules.IBakedModule;
import fr.estecka.variantscit.modules.IModuleWrapper;
import fr.estecka.variantscit.modules.ModuleList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;


public class CacheModule
implements IBakedModule, IModuleWrapper
{
	private final IBakedModule inner;
	private final WeakPropertyCache<Identifier> cache;

	public CacheModule(IBakedModule inner){
		this.inner = inner;
		this.cache = new WeakPropertyCache<>(inner.GetCacheKeys(), inner::GetModelForItem);
	}


/******************************************************************************/
/* # Baking                                                                   */
/******************************************************************************/

	@Override
	public int size() {
		return inner instanceof ModuleList list ? list.size() : 1;
	}

	@Override
	public List<IBakedModule> Unwrap() {
		return inner instanceof ModuleList list ? list : List.of(inner);
	}

	@Override
	public CacheKeySet GetCacheKeys() {
		return inner.GetCacheKeys();
	}

	@Override
	public ECachePolicy GetCachePolicy() {
		return ECachePolicy.UNWRAP;
	}


/******************************************************************************/
/* # Rendering                                                                */
/******************************************************************************/

	@Override
	public Identifier GetModelForItem(ItemStack stack) {
		return cache.GetOrCompute(stack);
	}


/******************************************************************************/
/* # Debug                                                                    */
/******************************************************************************/

	@Override
	public void Summary(CommandLogger logger) {
		logger.Error("Cache modules cannot be summarized. Please report this issue.");
	}
	@Override
	public Identifier Walkthrough(WalktroughLogger logger, ItemStack stack) {
		logger.Error("Cache modules cannot be walked through. Please report this issue.");
		return null;
	}

	@Override
	public IBakedModule Crawl(CommandLogger logger, ItemStack stack, boolean skip) {
		return this.inner.Crawl(logger, stack, skip);
	}

}
