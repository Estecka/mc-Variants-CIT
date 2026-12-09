package fr.estecka.variantscit.util.substitution;

import java.util.Map;

@FunctionalInterface
interface ISubstToken {
	String Substitute(Map<String,String> variables);
}
