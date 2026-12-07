package fr.estecka.variantscit.util.stringcodec;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.mojang.serialization.DataResult;

public final class StringCodecs
{
	static public final IStringCodec<String> Literal(String literal){
		return serial -> {
			return serial.startsWith(literal) ? 
				DataResult.success(new Parsed<>( literal, serial.substring(literal.length()) )):
				DataResult.error(()->"Literal not found. \n\tExpected: <"+literal+"> \n\tFound: <"+serial+">")
				;
		};
	}

	static public final IStringCodec<Character> Literal(char character){
		return Literal(String.valueOf(character)).Map(s->s.charAt(0));
	}

	static public final IStringCodec<String> Regex(String regex){
		return Regex(Pattern.compile(regex));
	}

	static public final IStringCodec<String> Regex(Pattern regex){
		return serial -> {
			Matcher matcher = regex.matcher(serial);
			return (matcher.find() && matcher.start()==0) ? 
				DataResult.success(new Parsed<>( serial.substring(0, matcher.end()), serial.substring(matcher.end()) )) :
				DataResult.error(()->"Regex does not match. \n\tExpected: <"+regex.toString()+"> \n\tFound: <"+serial+">")
				;
		};
	}
}
