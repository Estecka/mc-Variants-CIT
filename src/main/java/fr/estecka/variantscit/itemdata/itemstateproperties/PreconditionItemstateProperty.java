package fr.estecka.variantscit.itemdata.itemstateproperties;

import com.mojang.serialization.MapCodec;
import fr.estecka.variantscit.VariantsCitMod;
import fr.estecka.variantscit.itemdata.cache.WeakPropertyCache;
import fr.estecka.variantscit.itemdata.preconditions.IItemPrecondition;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;


public class PreconditionItemstateProperty
implements ConditionalItemModelProperty
{
	static public final Identifier ID = VariantsCitMod.Identifier("precondition");
	static public final MapCodec<PreconditionItemstateProperty> MAPCODEC = IItemPrecondition.CODEC
		.fieldOf(ID.toString())
		.xmap(PreconditionItemstateProperty::new, PreconditionItemstateProperty::precondition)
		;

	static public final void Register(){
		Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, ID, MAPCODEC);
	}

/******************************************************************************/

	private final IItemPrecondition precondition;
	private final WeakPropertyCache<Boolean> cache;

	public PreconditionItemstateProperty(IItemPrecondition precondition){
		this.precondition = precondition;
		this.cache = new WeakPropertyCache<>(this.precondition.GetCacheKeys(), this.precondition::Matches);
	}

	public IItemPrecondition precondition(){ return this.precondition; }

	@Override
	public boolean get(ItemStack stack, ClientLevel world, LivingEntity entity, int seed, ItemDisplayContext ctx) {
		return cache.GetOrCompute(stack);
	}

	@Override
	public MapCodec<? extends ConditionalItemModelProperty> type() {
		return MAPCODEC;
	}
}
