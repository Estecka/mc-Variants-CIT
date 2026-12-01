package fr.estecka.variantscit.itemdata.cache;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.function.Function;
import fr.estecka.variantscit.modules.cache.CacheKeySet;
import fr.estecka.variantscit.modules.cache.ICacheKey;
import net.minecraft.world.item.ItemStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

// TODO: Refactor CacheModule to use this.
public class WeakPropertyCache<T>
{
	private final ICacheKey[] properties;
	private final Function<ItemStack,T> computer;

	private final Int2ObjectMap<CacheEntry<T>> hashToVariant = new Int2ObjectOpenHashMap<>();
	private final ReferenceQueue<Object> expiredComponents = new ReferenceQueue<>();


	public WeakPropertyCache(CacheKeySet keys, Function<ItemStack,T> computer){
		this.computer = computer;
		this.properties = keys.stream().distinct().toArray(ICacheKey[]::new);
	}

	public T GetOrCompute(ItemStack stack) {
		this.ExpungeExpiredEntries();

		int hash = this.HashStack(stack);
		CacheEntry<T> entry = this.hashToVariant.get(hash);
		if (entry == null) {
			T variant = computer.apply(stack);
			entry = this.CreateEntry(hash, stack, variant);
		}
		return entry.variant;
	}

	/**
	 * @see {@linkplain java.util.Arrays#hashCode(Object[])}
	 */
	private int HashStack(ItemStack stack){
		int hash = 17;
		for (var prop : this.properties){
			hash = hash*31 + prop.GetPropertyHash(stack);
		}
		return hash;
	}

	/**
	 * @implNote As-is, an entry  where all registered components  are null will
	 * never  expire. This is limited  to one entry  per cache  though, so it is
	 * negligible, and such  an entry will likely  remain useful  for the entire
	 * lifetime of the cache.
	 */
	private CacheEntry<T> CreateEntry(int hash, ItemStack stack, T variant){
		WeakReference<?>[] weakRefs = new WeakReference[properties.length];

		for (int i=0; i<properties.length; ++i){
			Object ref = properties[i].GetReference(stack);
			if (ref != null)
				weakRefs[i] = new HashedWeakReference(hash, ref, this.expiredComponents);
		}

		CacheEntry<T> entry = new CacheEntry<>(variant, weakRefs);
		this.hashToVariant.put(hash, entry);
		return entry;
	}

	private void ExpungeExpiredEntries(){
		HashedWeakReference weakRef;
		while ((weakRef=(HashedWeakReference)expiredComponents.poll()) != null){
			this.hashToVariant.remove(weakRef.hash);
		}
	}

	static private class HashedWeakReference
	extends WeakReference<Object>
	{
		/**
		 * The key of the associated entry that must be cleared along with this
		 * reference.
		 */
		public final int hash;

		public HashedWeakReference(int hash, Object referent, ReferenceQueue<Object> queue){
			super(referent, queue);
			this.hash = hash;
		}
	}

	/**
	 * Weak references are kept around so that the weak reference itself doesn't
	 * get garbage collected  before its referee. Otherwise, references will not
	 * get enqueued, and the cache will never be cleared.
	 */
	private record CacheEntry<T>(T variant, WeakReference<?>[] components)
	{}
}
