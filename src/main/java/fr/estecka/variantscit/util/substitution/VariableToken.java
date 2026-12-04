package fr.estecka.variantscit.util.substitution;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import fr.estecka.variantscit.util.stringcodec.Parsed;

record VariableToken(String varname, String fallback, boolean allowEmpty)
implements ISubstToken
{
	static private final Pattern VARIABLE_PARSER = Pattern.compile("(?s-m)^\\$\\{(?<varname>[a-zA-Z0-9_]+)((?<mod>:?-)(?<fallback>[^\\$]*?))?}(?<remainder>.*)$");

	@Override
	public String Substitute(Map<String,String> variables){
		String value = variables.get(varname);
		if (value == null || (value.isEmpty() && !allowEmpty))
			value = fallback;
		return value;
	}

	@Override
	public String toString(){
		String r = varname;
		if (!fallback.isEmpty()){
			if (!allowEmpty)
				r += ':';
			r += '-' + fallback;
		}
		return "${"+r+"}";
	}

	static public Parsed<VariableToken> ParseNext(String input)
	throws IllegalArgumentException
	{
		Matcher matcher = VARIABLE_PARSER.matcher(input);
		if (!matcher.matches())
			throw new IllegalArgumentException("Invalid variable format near: \""+input+"\"");

		String varname = matcher.group("varname");
		String modifier = matcher.group("mod");
		String fallback = matcher.group("fallback");
		String remainder = matcher.group("remainder");

		boolean allowEmpty = modifier!=null && !modifier.startsWith(":");
		if (fallback == null)
			fallback = "";
		if (!Substitution.IsVarnameValid(varname))
			throw new IllegalArgumentException("Invalid variable name: \""+varname+"\"");

		return new Parsed<>(
			new VariableToken(varname, fallback, allowEmpty),
			remainder
		);
	}
}
