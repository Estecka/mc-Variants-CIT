package fr.estecka.variantscit.util.substitution;

import java.util.Map;
import org.apache.logging.log4j.core.lookup.StrSubstitutor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SubstitutionTest
{
	static private final Map<String,String> variables = Map.of(
		"foo", "FOO",
		"bar", "BAR",
		"empty", ""
	);

	private void TestApacheFormat(String format, String expected){
		String result = StrSubstitutor.replace(format, variables);
		Assertions.assertEquals(expected, result);
	}

	private void TestVcitFormat(String format, String expected){
		Substitution subst = Substitution.Parse(format).getOrThrow();
		String result = subst.Substitute(variables);
		Assertions.assertEquals(expected, result);
	}

	private void TestToString(String format){
		Substitution subst = Substitution.Parse(format).getOrThrow();
		String result = subst.toString();
		Assertions.assertEquals(format, result);
	}

	private void MustFail(String format){
		try {
			Substitution.Parse(format).getOrThrow();
		}
		catch(IllegalStateException e){
			return;
		}

		Assertions.fail();
	}

	/**
	 * Not using apache's substitution because of those unexpected behaviours
	 */
	// @Test
	public void TestApacheSubst(){
		TestApacheFormat("-${foo}-", "-FOO-");
		TestApacheFormat("-${bar}-", "-BAR-");
		TestApacheFormat("-${empty}-", "--");
		TestApacheFormat("-${null}-", "--"); // fail

		TestApacheFormat("-${null:-fallback}-", "-fallback-");
		TestApacheFormat("-${empty:-fallback}-", "-fallback-"); //fail

		TestApacheFormat("-${null-fallback}-", "-fallback-"); // fail
		TestApacheFormat("-${empty-fallback}-", "--"); // fail

	}

	@Test
	public void TestVcitSubst(){
		TestVcitFormat("-${foo}-", "-FOO-");
		TestVcitFormat("-${bar}-", "-BAR-");
		TestVcitFormat("-${empty}-", "--");
		TestVcitFormat("-${null}-", "--");

		TestVcitFormat("-${null:-fallback}-", "-fallback-");
		TestVcitFormat("-${empty:-fallback}-", "-fallback-");

		TestVcitFormat("-${null-fallback}-", "-fallback-");
		TestVcitFormat("-${empty-fallback}-", "--");

		TestVcitFormat("-${null:-}-", "--");
		TestVcitFormat("-${null:-}}-", "-}-");
		TestVcitFormat("-${null:-}o}-", "-o}-");
		MustFail("-${null:-$}-");
		MustFail("-${null:-${bar}}-");

		TestVcitFormat("${foo}${bar}", "FOOBAR");
		TestVcitFormat("${foo}\n${bar}", "FOO\nBAR");
		TestVcitFormat("${foo}\n\r${bar}", "FOO\n\rBAR");
	}

	@Test
	public void TestSubstToString(){
		TestToString("aaaa");
		TestToString("-${foo}-");
		TestToString("-${foo}-${bar}-${joe}-");
		TestToString("-${foo:-fall}-");
		TestToString("-${foo-fall}-");
	}
}
