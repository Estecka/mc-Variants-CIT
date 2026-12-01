package fr.estecka.variantscit.itemdata.itemstateproperties;

import com.mojang.serialization.MapCodec;
import fr.estecka.variantscit.VariantsCitMod;
import fr.estecka.variantscit.itemdata.preconditions.IItemPrecondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;


public record PreconditionItemstateProperty(IItemPrecondition precondition)
implements ConditionalItemModelProperty
{
	static public final Identifier ID = VariantsCitMod.Identifier("precondition");
	static public final MapCodec<PreconditionItemstateProperty> MAPCODEC = IItemPrecondition.CODEC
		.fieldOf(ID.toString())
		.xmap(PreconditionItemstateProperty::new, PreconditionItemstateProperty::precondition)
		;

	static public final void Register(){
		ConditionalItemModelProperties.ID_MAPPER.put(ID, MAPCODEC);
	}

	// TODO: Memoize
	@Override
	public boolean get(ItemStack stack, ClientLevel world, LivingEntity entity, int seed, ItemDisplayContext ctx) {
		return precondition.Matches(stack);
	}

	@Override
	public MapCodec<? extends ConditionalItemModelProperty> type() {
		return MAPCODEC;
	}
}
