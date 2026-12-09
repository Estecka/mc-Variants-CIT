package fr.estecka.variantscit.itemdata.transforms.impl;

import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import fr.estecka.variantscit.itemdata.containers.IDataContainer;
import fr.estecka.variantscit.itemdata.containers.RawDataContainer;
import fr.estecka.variantscit.itemdata.transforms.IDataTransform;

public class ParseNumberTransform<T extends Number>
implements IDataTransform.NullSafe
{
	static public final ParseNumberTransform<Integer> INT    = new ParseNumberTransform<>(Number::intValue,    Integer::parseInt  );
	static public final ParseNumberTransform<Long>    LONG   = new ParseNumberTransform<>(Number::longValue,   Long::parseLong    );
	static public final ParseNumberTransform<Float>   FLOAT  = new ParseNumberTransform<>(Number::floatValue,  Float::parseFloat  );
	static public final ParseNumberTransform<Double>  DOUBLE = new ParseNumberTransform<>(Number::doubleValue, Double::parseDouble);

	private final Function<Number,T> caster;
	private final Function<String,T> parser;

	public ParseNumberTransform(Function<Number,T> caster, Function<String,T> parser){
		this.caster = caster;
		this.parser = parser;
	}

	@Override
	public @Nullable IDataContainer NullSafeTransform(@NotNull IDataContainer input) {
		if (input.asNumber() instanceof Number number) {
			return RawDataContainer.<T>OfNullable(caster.apply(number));
		}
		else if (input.asString() instanceof String string) {
			try {
				return RawDataContainer.<T>OfNullable(parser.apply(string));
			}
			catch (NumberFormatException e){
				return null;
			}
		}
		else
			return null;
	}
}
