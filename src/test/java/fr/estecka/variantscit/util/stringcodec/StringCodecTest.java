package fr.estecka.variantscit.util.stringcodec;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import com.mojang.serialization.DataResult;
import fr.estecka.variantscit.util.stringcodec.Groups.*;


public class StringCodecTest
{

	private <T> void TestParse(IStringCodec<T> codec, String serial, T expected){
		DataResult<T> result = codec.Parse(serial);
		Assertions.assertEquals(expected, result.getOrThrow());
	}

	private <T> void TestConsume(IStringCodec<T> codec, String serial, T expectedResult, String expectedRemainder){
		DataResult<Parsed<T>> result = codec.Consume(serial);
		Assertions.assertEquals(expectedResult,    result.getOrThrow().result());
		Assertions.assertEquals(expectedRemainder, result.getOrThrow().remainder());
	}

	private <T> void FailConsume(IStringCodec<T> codec, String serial){
		DataResult<Parsed<T>> result = codec.Consume(serial);
		Assertions.assertThrows(IllegalStateException.class, result::getOrThrow);
	}

	private <T> void FailParse(IStringCodec<T> codec, String serial){
		DataResult<T> result = codec.Parse(serial);
		Assertions.assertThrows(IllegalStateException.class, result::getOrThrow);
	}


/******************************************************************************/

	@Test
	public void TestLiterals()
	{
		final IStringCodec<String> codecAbcd = StringCodecs.Literal("abcd");

		TestParse(codecAbcd, "abcd", "abcd");
		FailParse(codecAbcd, "abcde");
		FailParse(codecAbcd, "abc");

		TestConsume(codecAbcd, "abcd", "abcd", "");
		TestConsume(codecAbcd, "abcde", "abcd", "e");
		FailConsume(codecAbcd, "abc");
	}


	@Test
	public void TestRegexs()
	{
		final IStringCodec<String> codecAStar = StringCodecs.Regex("a*");
		final IStringCodec<String> codecAPlus = StringCodecs.Regex("a+");

		FailParse(codecAPlus, "");
		TestParse(codecAPlus, "a", "a");
		TestParse(codecAPlus, "aa", "aa");
		FailParse(codecAPlus, "abcd");
		FailParse(codecAPlus, "aaabcd");
		FailParse(codecAPlus, "bcd");
		FailConsume(codecAPlus, "bcd");
		TestConsume(codecAPlus, "abcd", "a", "bcd");
		TestConsume(codecAPlus, "aabcd", "aa", "bcd");

		TestParse(codecAStar, "", "");
		TestParse(codecAStar, "a", "a");
		TestParse(codecAStar, "aa", "aa");
		FailParse(codecAStar, "abcd");
		FailParse(codecAStar, "aaabcd");
		FailParse(codecAStar, "bcd");
		TestConsume(codecAStar, "bcd", "", "bcd");
		TestConsume(codecAStar, "abcd", "a", "bcd");
		TestConsume(codecAStar, "aaabcd", "aaa", "bcd");
	}

/******************************************************************************/

	private record A(String value) {}
	private record B(String value) {}
	private record C(String value) {}

	static private A a(String a){ return new A(a); }
	static private B b(String b){ return new B(b); }
	static private C c(String c){ return new C(c); }
	static private <TA,TB> G2<TA,TB> g2(TA a, TB b) { return new G2<>(a,b); }

	private final A a1 = a("a"), a2 = a("aa");
	private final B b1 = b("b"), b2 = b("bb");
	private final C c1 = c("c"), c2 = c("cc");
	private final B d1 = b("d"), d2 = b("dd");
	private final A e1 = a("e"), e2 = a("ee");

	static private final IStringCodec<A> codecA = StringCodecs.Regex("a+").Map(A::new);
	static private final IStringCodec<B> codecB = StringCodecs.Regex("b+").Map(B::new);
	static private final IStringCodec<C> codecC = StringCodecs.Regex("c+").Map(C::new);
	static private final IStringCodec<B> codecD = StringCodecs.Regex("d+").Map(B::new);
	static private final IStringCodec<A> codecE = StringCodecs.Regex("e+").Map(A::new);

	@Test
	public void TestComposite(){
		final IStringCodec<A> codecAXX1 = codecA.ThenDiscard(codecB).ThenDiscard(codecC);
		final IStringCodec<A> codecAXX2 = codecA.ThenDiscard(codecB.Then(codecC));

		TestParse(codecAXX1, "abc", a1);
		TestParse(codecAXX2, "abc", a1);
		TestParse(codecAXX1, "aabbcc", a2);
		TestParse(codecAXX2, "aabbcc", a2);
		FailConsume(codecAXX1, "bbcc");
		FailConsume(codecAXX2, "bbcc");
		FailConsume(codecAXX1, "");
		FailConsume(codecAXX2, "");

		final IStringCodec<B> codecXBX1 = IStringCodec.DiscardThen(codecA, codecB).ThenDiscard(codecC);
		final IStringCodec<B> codecXBX2 = IStringCodec.DiscardThen(codecA, codecB.ThenDiscard(codecC));

		TestParse(codecXBX1, "abc", b1);
		TestParse(codecXBX2, "abc", b1);
		TestParse(codecXBX1, "aabbcc", b2);
		TestParse(codecXBX2, "aabbcc", b2);
		FailConsume(codecXBX1, "aacc");
		FailConsume(codecXBX2, "aacc");
		FailConsume(codecXBX1, "");
		FailConsume(codecXBX2, "");

		final IStringCodec<G2<A,B>> codecAB = codecA.Then(codecB);
		final IStringCodec<G2<A,C>> codecAXC = codecA.ThenDiscard(codecB).Then(codecC);
		final IStringCodec<G2<B,C>> codecXBC1    = IStringCodec.DiscardThen(codecA, codecB.Then(codecC));
		final IStringCodec<G2<B,C>> codecXBC2 = IStringCodec.DiscardThen(codecA, codecB).Then(codecC);
		
		TestParse(codecAB, "ab", g2(a1, b1));
		TestParse(codecAB, "aabb", g2(a2, b2));
		TestConsume(codecAB, "abc", g2(a1, b1), "c");
		TestConsume(codecAB, "aabbcc", g2(a2, b2), "cc");
		
		TestParse(codecAXC, "abc", g2(a1, c1));
		TestParse(codecAXC, "aabbcc", g2(a2, c2));
		TestConsume(codecAXC, "abcd", g2(a1, c1), "d");
		TestConsume(codecAXC, "aabbccdd", g2(a2, c2), "dd");

		TestParse(codecXBC1, "abc", g2(b1, c1));
		TestParse(codecXBC2, "abc", g2(b1, c1));
		TestParse(codecXBC1, "aabbcc", g2(b2, c2));
		TestParse(codecXBC2, "aabbcc", g2(b2, c2));
		FailConsume(codecXBC1, "bc");
		FailConsume(codecXBC2, "bc");

		final IStringCodec<G2<G2<A,B>,C>> codecABC1  = codecA.Then(codecB).Then(codecC);
		final IStringCodec<G2<A,G2<B,C>>> codecABC2 = codecA.Then(codecB.Then(codecC));

		TestParse(codecABC1, "abc", g2(g2(a1, b1), c1));
		TestParse(codecABC2, "abc", g2(a1, g2(b1, c1)));
		TestParse(codecABC1, "aabbcc", g2(g2(a2, b2), c2));
		TestParse(codecABC2, "aabbcc", g2(a2, g2(b2, c2)));
		FailParse(codecABC1, "abcd");
		FailParse(codecABC2, "abcd");
		FailConsume(codecABC1, "abdc");
		FailConsume(codecABC2, "abdc");
	}

	@Test
	public void TestGroup(){
		final IStringCodec<G2<A,B>> codecGroup2 = IStringCodec.Group(G2::new, codecA, codecB);
		final IStringCodec<G3<A,B,C>> codecGroup3 = IStringCodec.Group(G3::new, codecA, codecB, codecC);
		final IStringCodec<G4<A,B,C,B>> codecGroup4 = IStringCodec.Group(G4::new, codecA, codecB, codecC, codecD);
		final IStringCodec<G5<A,B,C,B,A>> codecGroup5 = IStringCodec.Group(G5::new, codecA, codecB, codecC, codecD, codecE);

		TestParse(codecGroup2, "ab", new G2<>(a1, b1));
		TestParse(codecGroup3, "abc", new G3<>(a1, b1, c1));
		TestParse(codecGroup4, "abcd", new G4<>(a1, b1, c1, d1));
		TestParse(codecGroup5, "abcde", new G5<>(a1, b1, c1, d1, e1));

		TestParse(codecGroup2, "aabb", new G2<>(a2, b2));
		TestParse(codecGroup3, "aabbcc", new G3<>(a2, b2, c2));
		TestParse(codecGroup4, "aabbccdd", new G4<>(a2, b2, c2, d2));
		TestParse(codecGroup5, "aabbccddee", new G5<>(a2, b2, c2, d2, e2));

		TestConsume(codecGroup2, "aabbccddee", new G2<>(a2, b2), "ccddee");
		TestConsume(codecGroup3, "aabbccddee", new G3<>(a2, b2, c2), "ddee");
		TestConsume(codecGroup4, "aabbccddee", new G4<>(a2, b2, c2, d2), "ee");
		TestConsume(codecGroup5, "aabbccddee", new G5<>(a2, b2, c2, d2, e2), "");

		FailConsume(codecGroup2, "a");
		FailConsume(codecGroup3, "ab");
		FailConsume(codecGroup4, "abc");
		FailConsume(codecGroup5, "abcd");

		FailConsume(codecGroup2, "acbde");
		FailConsume(codecGroup3, "acbde");
		FailConsume(codecGroup4, "acbde");
		FailConsume(codecGroup5, "acbde");
	}

/******************************************************************************/

	static private List<Character> charlist(String string){
		return IntStream.range(0, string.length())
			.mapToObj(i->string.charAt(i))
			.toList()
			;
	}

	@Test
	public void TestEither(){
		final IStringCodec<Character> codecAB = IStringCodec.Either(StringCodecs.Literal('a'), StringCodecs.Literal('b'));
		final IStringCodec<List<Character>> codecABPlus = codecAB.Repeating(1,3);

		TestParse(codecAB, "a", 'a');
		TestParse(codecAB, "b", 'b');
		FailParse(codecAB, "aa");
		FailParse(codecAB, "bb");
		FailParse(codecAB, "cc");
		FailParse(codecAB, "");

		TestParse(codecABPlus, "a", charlist("a"));
		TestParse(codecABPlus, "b", charlist("b"));
		TestParse(codecABPlus, "aa", charlist("aa"));
		TestParse(codecABPlus, "ab", charlist("ab"));
		TestParse(codecABPlus, "aba", charlist("aba"));
		FailParse(codecABPlus, "abab");
		FailParse(codecABPlus, "abc");
		FailParse(codecABPlus, "");
		TestParse(codecAB.Repeating(), "", charlist(""));

		final IStringCodec<List<Character>> codecAPlus = StringCodecs.Literal('a').Repeating(1,3);
		final IStringCodec<List<Character>> codecBPlus = StringCodecs.Literal('b').Repeating(1,3);
		final IStringCodec<List<Character>> codecAPlusBPlus = IStringCodec.Either(codecAPlus, codecBPlus);

		TestParse(codecAPlusBPlus, "a", charlist("a"));
		TestParse(codecAPlusBPlus, "b", charlist("b"));
		TestParse(codecAPlusBPlus, "aa", charlist("aa"));
		TestParse(codecAPlusBPlus, "aa", charlist("aa"));
		FailParse(codecAPlusBPlus, "ab");
		FailParse(codecAPlusBPlus, "aaaa");
		FailParse(codecAPlusBPlus, "abc");
		FailParse(codecAPlusBPlus, "");
	}
}
