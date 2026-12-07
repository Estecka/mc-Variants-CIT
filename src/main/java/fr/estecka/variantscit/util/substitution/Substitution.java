package fr.estecka.variantscit.util.substitution;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import fr.estecka.variantscit.VariantsCitMod;
import fr.estecka.variantscit.util.stringcodec.IStringCodec;
import fr.estecka.variantscit.util.stringcodec.Parsed;
import fr.estecka.variantscit.util.stringcodec.StringCodecs;


public class Substitution
{
	static public final Codec<Substitution> CODEC = Codec.STRING.comapFlatMap(Substitution::Parse, Substitution::toString);
	static public final Codec<String> VARNAME_CODEC = ExtraCodecs.NON_EMPTY_STRING.validate(Substitution::ValidateVarname);

	static public final Pattern VARNAME_REGEX = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");

	static public final IStringCodec<String> VARSTART_STRCODEC = StringCodecs.Literal("${");
	static public final IStringCodec<String> VARNAME_STRCODEC = StringCodecs.Regex(VARNAME_REGEX);
	static public final IStringCodec<String> VAREND_STRCODEC = StringCodecs.Literal("}");

	private ISubstToken[] tokens;

	private Substitution(List<ISubstToken> tokens){
		this.tokens = tokens.toArray(i->new ISubstToken[i]);
	}

	public String Substitute(Map<String,String> variables){
		StringBuilder builder = new StringBuilder();
		for (ISubstToken t : this.tokens)
			builder.append(t.Substitute(variables));
		return builder.toString();
	}

	@Override
	public String toString(){
		StringBuilder builder = new StringBuilder();
		for (ISubstToken t : this.tokens)
			builder.append(t.toString());
		return builder.toString();
	}

	public boolean Matches(Set<String> varnames){
		int matchcount = 0;
		for (ISubstToken token : this.tokens)
		if (token instanceof VariableToken varToken){
			if (!varnames.contains(varToken.varname()))
				return false;
			else
				++matchcount;
		}

		return matchcount == varnames.size();
	}

	public void MatchWarning(Set<String> varnames){
		if (!this.Matches(varnames))
			VariantsCitMod.LOGGER.warn("Format \"{}\" does not match the provided list of variables.", this);
	}


/******************************************************************************/
/* # Parser                                                                   */
/******************************************************************************/

	static public DataResult<Substitution> Parse(String input)
	{
		List<ISubstToken> result = new ArrayList<>();

		String remainder = input;
		while (!remainder.isEmpty()) {
			Parsed<? extends ISubstToken> parsed;
			try {
				if (!remainder.startsWith("$"))
					parsed = LiteralToken.ParseNext(remainder);
				else
					parsed = VariableToken.ParseNext(remainder);
			} catch (IllegalArgumentException e) {
				return DataResult.error(e::getMessage);
			}

			result.add(parsed.result());
			remainder = parsed.remainder();
		}

		return DataResult.success(new Substitution(result));
	}

	static public final DataResult<String> ValidateVarname(String input){
		if (IsVarnameValid(input))
			return DataResult.success(input);
		else
			return DataResult.error(()->"Invalid character in string: "+input);
	}

	static public final boolean IsVarnameValid(String input){
		return VARNAME_REGEX.matcher(input).matches();
	}
}
