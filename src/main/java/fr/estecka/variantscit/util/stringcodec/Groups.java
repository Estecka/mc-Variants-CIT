package fr.estecka.variantscit.util.stringcodec;

import java.util.function.BiFunction;
import org.apache.commons.lang3.function.TriFunction;

public class Groups
{
	public record G2<A,B>(A a, B b)
	{
		@FunctionalInterface
		static public interface Merger<A,B,O>
		extends BiFunction<A,B,O>
		{}
		public <O> O Merge(Merger<A,B,O> merger){
			return merger.apply(a,b);
		}
		public <C> G3<A,B,C> Append(C c){
			return new G3<>(a, b, c);
		}
	}

	public record G3<A,B,C>(A a, B b, C c) {
		@FunctionalInterface
		static public interface Merger<A,B,C,O>
		extends TriFunction<A,B,C,O>
		{}
		public <O> O Merge(Merger<A,B,C,O> merger){
			return merger.apply(a,b,c);
		}
		public <D> G4<A,B,C,D> Append(D d){
			return new G4<>(a, b, c, d);
		}
	}

	public record G4<A,B,C,D>(A a, B b, C c, D d) {
		@FunctionalInterface
		static public interface Merger<A,B,C,D,O>{
			O apply(A a, B b, C c, D d);
		}
		public <O> O Merge(Merger<A,B,C,D,O> merger){
			return merger.apply(a,b,c,d);
		}
		public <E> G5<A,B,C,D,E> Append(E e){
			return new G5<>(a, b, c, d, e);
		}
	}

	public record G5<A,B,C,D,E>(A a, B b, C c, D d, E e) {
		@FunctionalInterface
		static public interface Merger<A,B,C,D,E,O>{
			O apply(A a, B b, C c, D d, E e);
		}
		public <O> O Merge(Merger<A,B,C,D,E,O> merger){
			return merger.apply(a,b,c,d,e);
		}
	}
}
