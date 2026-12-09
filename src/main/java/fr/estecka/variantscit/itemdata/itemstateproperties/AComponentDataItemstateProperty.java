package fr.estecka.variantscit.itemdata.itemstateproperties;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import fr.estecka.variantscit.VCitRegistries;
import fr.estecka.variantscit.VariantsCitMod;
import fr.estecka.variantscit.itemdata.cache.WeakPropertyCache;
import fr.estecka.variantscit.itemdata.containers.IDataContainer;
import fr.estecka.variantscit.itemdata.extractors.IDataExtractor;
import fr.estecka.variantscit.itemdata.cache.CacheKeySet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;


public abstract class AComponentDataItemstateProperty<T>
{
	static public final Identifier ID = VariantsCitMod.Identifier("item_property");
	static protected final MapCodec<IDataExtractor> SUPER_MAPCODEC = VCitRegistries.ITEM_PROPERTIES.mapCodec.fieldOf(ID.toString());

	static public final void Register(){
		SelectItemModelProperties     .ID_MAPPER.put(ID, SelectProperty.TYPE);
		ConditionalItemModelProperties.ID_MAPPER.put(ID, ConditionProperty.MAPCODEC);
		RangeSelectItemModelProperties.ID_MAPPER.put(ID, RangeProperty.MAPCODEC);
	}

/******************************************************************************/

	protected final IDataExtractor property;
	protected final WeakPropertyCache<T> cache;

	public AComponentDataItemstateProperty(IDataExtractor itemProperty){
		this.property = itemProperty;
		this.cache = new WeakPropertyCache<>(
			CacheKeySet.Of(property.GetCacheKey()),
			stack -> this.ConvertData(property.Extract(stack))
		);
	}

	public IDataExtractor property(){
		return this.property;
	}

	public abstract T ConvertData(IDataContainer data);


/******************************************************************************/
/* # Impl                                                                     */
/******************************************************************************/

	static public class ConditionProperty
	extends AComponentDataItemstateProperty<Boolean>
	implements ConditionalItemModelProperty
	{
		static public final MapCodec<ConditionProperty> MAPCODEC = SUPER_MAPCODEC
			.xmap(ConditionProperty::new, ConditionProperty::property)
			;

		public ConditionProperty(IDataExtractor property){super(property);}

		@Override
		public Boolean ConvertData(IDataContainer data) {
			return data != null;
		}

		@Override
		public boolean get(ItemStack stack, ClientLevel world, LivingEntity entity, int seed, ItemDisplayContext ctx) {
			return cache.GetOrCompute(stack);
		}

		@Override
		public MapCodec<? extends ConditionalItemModelProperty> type() {
			return MAPCODEC;
		}
	}


	static public class RangeProperty
	extends AComponentDataItemstateProperty<Float>
	implements RangeSelectItemModelProperty
	{
		static public final MapCodec<RangeProperty> MAPCODEC = SUPER_MAPCODEC.xmap(RangeProperty::new, RangeProperty::property);
		public RangeProperty(IDataExtractor property){super(property);}

		@Override
		public Float ConvertData(IDataContainer data) {
			Number num = (data==null) ? null : data.asNumber();
			return (num==null) ? 0f : num.floatValue();
		}

		@Override
		public float get(ItemStack stack, ClientLevel world, ItemOwner entity, int seed) {
			return cache.GetOrCompute(stack);
		}

		@Override
		public MapCodec<? extends RangeSelectItemModelProperty> type() {
			return MAPCODEC;
		}
	}


	// TODO: Make similar to `component` select property
	static public class SelectProperty
	extends AComponentDataItemstateProperty<String>
	implements SelectItemModelProperty<String>
	{
		static public final MapCodec<SelectProperty> MAPCODEC = SUPER_MAPCODEC.xmap(SelectProperty::new, SelectProperty::property);
		public SelectProperty(IDataExtractor property){super(property);}

		static public final Type<SelectProperty, String> TYPE = Type.create(MAPCODEC, Codec.STRING);

		@Override
		public String ConvertData(IDataContainer data) {
			return IDataContainer.NullableAsString(data);
		}

		@Override
		public String get(ItemStack stack, ClientLevel world, LivingEntity entity, int seed, ItemDisplayContext ctx) {
			return cache.GetOrCompute(stack);
		}

		@Override
		public Type<? extends SelectItemModelProperty<String>, String> type() {
			return TYPE;
		}

		// 1.21.5+
		@Override
		public Codec<String> valueCodec() {
			return Codec.STRING;
		}
	}
}
