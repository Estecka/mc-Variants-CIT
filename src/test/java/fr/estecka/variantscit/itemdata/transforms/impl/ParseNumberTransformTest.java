package fr.estecka.variantscit.itemdata.transforms.impl;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import fr.estecka.variantscit.itemdata.containers.IDataContainer;
import fr.estecka.variantscit.itemdata.containers.RawDataContainer;
import static fr.estecka.variantscit.itemdata.transforms.impl.ParseNumberTransform.INT;
import static fr.estecka.variantscit.itemdata.transforms.impl.ParseNumberTransform.LONG;
import static fr.estecka.variantscit.itemdata.transforms.impl.ParseNumberTransform.FLOAT;
import static fr.estecka.variantscit.itemdata.transforms.impl.ParseNumberTransform.DOUBLE;


public class ParseNumberTransformTest
{
	static private <T extends Number> void TestCast(Class<T> clazz, ParseNumberTransform<T> transform, T expected, Number original){
		IDataContainer dataResult = transform.LooseTypedTransform(RawDataContainer.<Number>OfNullable(original));
		Assertions.assertEquals((dataResult==null), (expected==null));
		if (expected != null){
			Number result = dataResult.asNumber();
			Assertions.assertTrue(clazz.isAssignableFrom(result.getClass()));
			Assertions.assertEquals(expected, dataResult.asNumber());
		}

	}

	static private <T extends Number> void TestParse(Class<T> clazz, ParseNumberTransform<T> transform, T expected, String string){
		IDataContainer dataResult = transform.LooseTypedTransform(RawDataContainer.<String>OfNullable(string));
		Assertions.assertEquals((dataResult==null), (expected==null));
		if (expected != null){
			Number result = dataResult.asNumber();
			Assertions.assertTrue(clazz.isAssignableFrom(result.getClass()));
			Assertions.assertEquals(expected, dataResult.asNumber());
		}

	}

	@Test
	public void TestIntCast(){
		TestCast(Integer.class, INT, 1, 1.0 );
		TestCast(Integer.class, INT, 1, 1.0f);
		TestCast(Integer.class, INT, 1, 1   );
		TestCast(Integer.class, INT, 1, 1L  );
		TestCast(Integer.class, INT, 1, 1.5f);
		TestCast(Integer.class, INT, 1, 1.5f);
	}

	@Test
	public void TestIntParse(){
		TestParse(Integer.class, INT, null, "bad" );
		TestParse(Integer.class, INT, null, "10x" );
		TestParse(Integer.class, INT,    1, "1"   );
		TestParse(Integer.class, INT,   -1, "-1"  );
		TestParse(Integer.class, INT, null, "10.0");
		TestParse(Integer.class, INT, null, "10.5");
	}

	@Test
	public void TestLongCast(){
		TestCast(Long.class, LONG, 1L, 1.0 );
		TestCast(Long.class, LONG, 1L, 1.0f);
		TestCast(Long.class, LONG, 1L, 1   );
		TestCast(Long.class, LONG, 1L, 1L  );
		TestCast(Long.class, LONG, 1L, 1.0f);
		TestCast(Long.class, LONG, 1L, 1.5f);
	}

	@Test
	public void TestLongParse(){
		TestParse(Long.class, LONG, null, "bad" );
		TestParse(Long.class, LONG, null, "10x" );
		TestParse(Long.class, LONG,   1L, "1"   );
		TestParse(Long.class, LONG,  -1L, "-1"  );
		TestParse(Long.class, LONG, null, "10.0");
		TestParse(Long.class, LONG, null, "10.5");
	}

	@Test
	public void TestFloatCast(){
		TestCast(Float.class, FLOAT,  1.0f, 1.0 );
		TestCast(Float.class, FLOAT,  1.0f, 1.0f);
		TestCast(Float.class, FLOAT, -1.0f, -1  );
		TestCast(Float.class, FLOAT,  1.0f, 1L  );
		TestCast(Float.class, FLOAT,  1.5f, 1.5f);
		TestCast(Float.class, FLOAT,  1.5f, 1.5f);
	}

	@Test
	public void TestFloatParse(){
		TestParse(Float.class, FLOAT,  null, "bad" );
		TestParse(Float.class, FLOAT,  null, "10x" );
		TestParse(Float.class, FLOAT,   -1f, "-1"  );
		TestParse(Float.class, FLOAT,   10f, "10"  );
		TestParse(Float.class, FLOAT,   10f, "10.0");
		TestParse(Float.class, FLOAT, 10.5f, "10.5");
	}

	@Test
	public void TestDoubleCast(){
		TestCast(Double.class, DOUBLE,  1.0, 1.0 );
		TestCast(Double.class, DOUBLE,  1.0, 1.0f);
		TestCast(Double.class, DOUBLE, -1.0, -1  );
		TestCast(Double.class, DOUBLE,  1.0, 1L  );
		TestCast(Double.class, DOUBLE,  1.5, 1.5f);
		TestCast(Double.class, DOUBLE,  1.5, 1.5f);
	}

	@Test
	public void TestDoubleParse(){
		TestParse(Double.class, DOUBLE, null, "bad" );
		TestParse(Double.class, DOUBLE, null, "10x" );
		TestParse(Double.class, DOUBLE, -1.0, "-1"  );
		TestParse(Double.class, DOUBLE, 10.0, "10"  );
		TestParse(Double.class, DOUBLE, 10.0, "10.0");
		TestParse(Double.class, DOUBLE, 10.5, "10.5");
	}

}
