package fr.estecka.variantscit.util.stringcodec;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import fr.estecka.variantscit.util.stringcodec.Groups.*;

@FunctionalInterface
public interface IStringCodec<T>
{
	DataResult<Parsed<T>> ConsumeUnsafe(String serial);

	default public DataResult<Parsed<T>> Consume(String serial){
		DataResult<Parsed<T>> result;
		try {
			result = this.ConsumeUnsafe(serial);
		}
		catch (Exception e){
			return DataResult.error(e::getMessage);
		}

		if (serial.length() <= result.getOrThrow().remainder().length()){
			throw new RuntimeException("StringCodec "+ this.getClass()
				+ " succeeded without consuming any characters. This is a bug."
				+ "\n\tSerial: \"" + serial+ "\""
			);
		}

		return result;
	}

	default public DataResult<T> Parse(String serial){
		return this.Consume(serial).flatMap(parsed->
			parsed.remainder().isEmpty() ?
				DataResult.success(parsed.result()) :
				DataResult.error(()->"Leftover characters: \""+parsed.remainder()+"\"", parsed.result())
		);
	}


/******************************************************************************/
/* # Modifiers                                                                */
/******************************************************************************/

	default public <U> IStringCodec<U> FlatMap(Function<T,DataResult<U>> mapper){
		return serial -> {
			return this.Consume(serial).flatMap(parsed -> {
				return mapper.apply(parsed.result()).map(r->new Parsed<>(r, parsed.remainder()));
			});
		};
	}

	default public <U> IStringCodec<U> Map(Function<T,U> mapper){
		return serial -> {
			return this.Consume(serial).map(parsed -> {
				return new Parsed<>(mapper.apply(parsed.result()), parsed.remainder());
			});
		};
	}

	default public <U> IStringCodec<G2<T,U>> Then(IStringCodec<U> nextCodec){
		return serial -> {
			return this.Consume(serial).flatMap(parsedA -> {
				return nextCodec.Consume(parsedA.remainder()).map(parsedB->{
					return new Parsed<G2<T,U>>(new G2<>(parsedA.result(), parsedB.result()), parsedB.remainder());
				});
			});
		};
	}

	default public <U,V> IStringCodec<V> Then(IStringCodec<U> nextCodec, G2.Merger<T,U,V> merger){
		return this.Then(nextCodec).Map(group->merger.apply(group.a(), group.b()));
	}

	default public IStringCodec<T> ThenDiscard(IStringCodec<?> nextCodec){
		return this.Then(nextCodec).Map(G2::a);
	}

	default public IStringCodec<T> ThenDiscard(String literal) {
		return this.ThenDiscard(StringCodecs.Literal(literal));
	}

	static public <T> IStringCodec<T> DiscardThen(IStringCodec<?> prefix, IStringCodec<T> maincodec){
		return prefix.Then(maincodec).Map(G2::b);
	}

	static public <T> IStringCodec<T> DiscardThen(String prefix, IStringCodec<T> maincodec){
		return DiscardThen(StringCodecs.Literal(prefix), maincodec);
	}

	static public <T> IStringCodec<T> Either(IStringCodec<T> mainCodec, IStringCodec<T> alternative){
		return serial -> {
			DataResult<Parsed<T>> result1;
			DataResult<Parsed<T>> result2;
			DataResult<Parsed<T>> result;

			result = result1 = mainCodec.Consume(serial);
			if (result.isError()){
				result = result2 = alternative.Consume(serial);
				if (result2.isError()){
					result = DataResult.error(()->"Failed to parse either: "
						+ "\n\tFirst: " + result1.error().get()
						+ "\n\tSecond: " + result2.error().get()
						+ "\n\tSerial: \"" + serial+ "\""
					);
				}
			}

			return result;
		};
	}

	default public IStringCodec<List<T>> Repeating(){
		return Repeating(-1, Integer.MAX_VALUE);
	}
	default public IStringCodec<List<T>> Repeating(int min){
		return Repeating(min, Integer.MAX_VALUE);
	}
	default public IStringCodec<List<T>> Repeating(int min, int max){
		return serial -> {
			String remainder = serial;
			List<T> result = new ArrayList<>();

			DataResult<Parsed<T>> lastAttempt = this.Consume(remainder);
			for ( ; lastAttempt.isSuccess(); lastAttempt=this.Consume(remainder)){
				result.add(lastAttempt.getOrThrow().result());
				remainder = lastAttempt.getOrThrow().remainder();

				if (max < result.size()){
					final String remainderFinal = remainder;
					return DataResult.error(()->"Too many elements elements,"
						+ "expected " + min + ", found "+ result.size()
						+ ": " + remainderFinal
					);
				}
			}

			if (result.size() < min){
				String err = lastAttempt.error().get().message();
				return DataResult.error(()-> "Not enough elements, expected "
					+ min + ", found "+ result.size() + ":\n" + err
				);
			}

			return DataResult.success(new Parsed<>(result, remainder));
		};
	}

/******************************************************************************/
/* # Grouping                                                                 */
/******************************************************************************/

	static public <O,A,B> IStringCodec<O> Group(
		G2.Merger<A,B,O> merger,
		IStringCodec<A> a,
		IStringCodec<B> b
	){
		return a.Then(b, merger);
	}

	static public <O,A,B,C> IStringCodec<O> Group(
		G3.Merger<A,B,C,O> merger,
		IStringCodec<A> a,
		IStringCodec<B> b,
		IStringCodec<C> c
	){
		return a.Then(b, G2::new)
			.<C,G3<A,B,C>>Then(c, G2::Append)
			.Map(g->g.Merge(merger))
			;
	}

	static public <O,A,B,C,D> IStringCodec<O> Group(
		G4.Merger<A,B,C,D,O> merger,
		IStringCodec<A> a,
		IStringCodec<B> b,
		IStringCodec<C> c,
		IStringCodec<D> d
	){
		return a.Then(b, G2::new)
			.<C,G3<A,B,C>>Then(c, G2::Append)
			.<D,G4<A,B,C,D>>Then(d, G3::Append)
			.Map(g->g.Merge(merger))
			;
	}

	static public <O,A,B,C,D,E> IStringCodec<O> Group(
		G5.Merger<A,B,C,D,E,O> merger,
		IStringCodec<A> a,
		IStringCodec<B> b,
		IStringCodec<C> c,
		IStringCodec<D> d,
		IStringCodec<E> e
	){
		return a.Then(b, G2::new)
			.<C,G3<A,B,C>>Then(c, G2::Append)
			.<D,G4<A,B,C,D>>Then(d, G3::Append)
			.<E,G5<A,B,C,D,E>>Then(e, G4::Append)
			.Map(g->g.Merge(merger))
			;
	}

}
