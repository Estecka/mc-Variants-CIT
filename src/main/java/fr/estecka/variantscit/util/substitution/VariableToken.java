package fr.estecka.variantscit.util.substitution;

import java.util.Map;

record VariableToken(String varname)
implements ISubstToken
{
	@Override
	public String Substitute(Map<String,String> variables){
		return variables.getOrDefault(varname, "");
	}

	@Override
	public String toString(){
		return "${"+varname+"}";
	}

	static public ParsedToken<VariableToken> ParseNext(String input)
	throws IllegalArgumentException
	{
		int end;
		String name;

		if (input.startsWith("${")
		&& (end = input.indexOf("}")) > 2
		&& Substitution.IsVarnameValid( name = input.substring(2, end) )
		){
			return new ParsedToken<>(
				new VariableToken(name),
				input.substring(end+1)
			);
		}
		else
			throw new IllegalArgumentException("Invalid variable format");
	}
}
