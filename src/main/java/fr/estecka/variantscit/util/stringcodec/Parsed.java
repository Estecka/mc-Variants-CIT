package fr.estecka.variantscit.util.stringcodec;

public record Parsed<T>(
	T result,
	String remainder
)
{}
