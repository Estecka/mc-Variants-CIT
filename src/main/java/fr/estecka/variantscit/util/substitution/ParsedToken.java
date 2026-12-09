package fr.estecka.variantscit.util.substitution;

record ParsedToken<T extends ISubstToken>(T token, String remainder)
{}
