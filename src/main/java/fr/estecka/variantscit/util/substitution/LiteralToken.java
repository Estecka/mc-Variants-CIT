package fr.estecka.variantscit.util.substitution;

import java.util.Map;

record LiteralToken(String literal)
implements ISubstToken
{
	@Override
	public String Substitute(Map<String,String> variables){
		return literal;
	}

	@Override
	public String toString(){
		return literal;
	}

	static public ParsedToken<LiteralToken> ParseNext(String input)
	throws IllegalArgumentException
	{
		int end = input.indexOf("$");
		if (end < 0)
			end = input.length();

		String literal = input.substring(0, end);

		// // TODO: was relevant to component_format, but can't be used in templates.
		// if (Identifier.tryParse(literal) != null)
			return new ParsedToken<>( new LiteralToken(literal), input.substring(end) );
		// else {
		// 	throw new IllegalArgumentException("Invalid character in path: "+literal);
		// }
	}
}
