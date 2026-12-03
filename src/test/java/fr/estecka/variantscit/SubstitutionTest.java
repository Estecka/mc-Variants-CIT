package fr.estecka.variantscit;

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

	/**
	 * Not using apache's substitution because of those unexpected behaviours
	 */
	// @Test
	public void TestApache(){
		TestApacheFormat("-${foo}-", "-FOO-");
		TestApacheFormat("-${bar}-", "-BAR-");

		TestApacheFormat("-${null}-", "--");
		TestApacheFormat("-${null:-fallback}-", "-fallback-");
		TestApacheFormat("-${null-fallback}-", "-fallback-"); // fail

		TestApacheFormat("-${empty}-", "--");
		TestApacheFormat("-${empty-fallback}-", "--"); // fail
		TestApacheFormat("-${empty:-fallback}-", "-fallback-"); //fail

	}
}
