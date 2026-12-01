package fr.estecka.variantscit.modules.libraries;

import org.jetbrains.annotations.Nullable;
import fr.estecka.variantscit.commands.CommandLogger;
import fr.estecka.variantscit.itemdata.cache.ICacheKey;
import fr.estecka.variantscit.modules.cache.ECachePolicy;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface IGenericCitModule<L>
extends ICacheKey.Cacheable
{
	@Nullable Identifier GetItemModel(ItemStack stack, L library);
	ECachePolicy GetCachePolicy();

	default @Nullable Identifier Walkthrough(ItemStack stack, L library, CommandLogger logger){
		return this.GetItemModel(stack, library);
	}

	default boolean AcceptsVariant(Identifier variantId){
		return true;
	}
}
