package fr.estecka.variantscit.util;

public record Parsed<T>(
	T result,
	String remainder
)
{}
