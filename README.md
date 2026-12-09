# Variants-CIT
An alternative CIT format designed to handle large amounts of variants.

This mod excels in scenarios where one item has many variants all based on the same pieces of data. It yields better performances when extreme amounts of CITs are available, and uses a resource format that is less redundant, requiring only one short file to configure all possible variants of an item at once.

Assigning models on a case-by-case basis (similar to how Optifine-CIT handles it) is still possible, but does not boast the same performances.

## Resource Pack Format
This is a quick showcase. Refer to [**The Wiki**](https://github.com/Estecka/mc-Variants-CIT/wiki) for a complete guide.

### Case-by-case variants
The system that works closest to optifine, and probably the best starting point for beginner.
This is not necessarily the most efficient system, but it can do pretty much anything.

```jsonc
{
	"item": "trident", // The affected item type(s)
	"assetGen": "item_model/trident", // Auto-generate models from textures (if models are missing)

	"type": "predicates",
	"parameters": {
		"predicates":
		[
			{
				"modelId": "zeus_smite",
				"precondition": {
					"enchantments.channeling": { "greater_or_equals": 1 }
				}
			},
			{
				"modelId": "jupiter_syphon",
				"precondition": {
					"enchantments.riptide": { "greater_or_equals": 1 }
				}
			}
			// etc
		]
	}
}
```
Here `zeus_smite` can refer to either `item/zeus_smite.json`, `models/item/zeus_smite.json`, or `textures/item/zeus_smite.png`, depending on what you provided in your pack.

### Fully automatic variants-to-model association

This is the system that the mod was originally built around.

The format revolves around item variants being automatically associated to models or textures with matching names.
Instead of defining separate conditions for every variants, you define a single rule that governs all variants in a collection, (so-called **modules**). The module only needs to know what item is affected, how to figure out an item's variant ID, and what folder to search for models.

Common use cases have pre-built module types.
Here's a simple module that would change the texture of enchanted books :
```jsonc
{
	"items": "enchanted_book",
	"assetGen": "item_model/generated",

	// The folder containing the possible models or textures.
	"modelPrefix": "book_cit/",
	// This will search all of:
	// 1. items/book_cit/
	// 2. models/item/book_cit/
	// 3. textures/item/book_cit/

	"type": "stored_entchantment", // How to compute the item's "variant ID"
	"parameters": { // Extra options specific to the module's type
		"levelSeparator": "_lvl_" // Include enchantment level in the variant ID
	}
}
```
Here, a book with the enchantment `minecraft:unbreaking` at level 2 will have the variant ID `minecraft:unbreaking_lvl_2`, and thus use the texture stored at `/assets/minecraft/textures/item/book_cit/unbreaking_lvl_2.png`.
This single module will work for every possible enchantment, vanilla or modded, so long as a corresponding texture exists.

### Automatic variants based on custom data
The module types `component_data`/`_format`/`_threshold` are the more generic types for computing variant IDs. Those can work off any component, and transform its value using a variety of data functions:

```jsonc
{
	"items": "suspicious_stew",
	"assetGen": "item_model/generated",

	"modelPrefix": "suspicious_stew_cit/",

	"type": "component_data",
	"parameters": {
		"componentType": "suspicious_stew_effects", // The component containing the variant ID
		"nbtPath": "[0].id" // The location of the variant ID in the component.
	}
}
```

```jsonc
{
	"items": "diamond_sword",
	"assetGen": "item_model/handheld",

	"modelPrefix": "named_swords/",

	"type": "component_data",
	"parameters": {
		"property": "display_name",
		"transform": [
			{
				"function": "regex",
				// Pattern matching,..
				"regex": "(?i)(.*'s )?(Great |Grand )?(?<itemName>.*(sword|dagger))",
				// ... and preserve only a portion of the name.
				"substitution": "$itemName"
				// (E.g: "steev18's great Steel Sword" => "Steel Sword")
			}
			{
				// Turns any text into a valid identifier
				"function": "sanitize"
				// (E.g: "Steel Sword" => "minecraft:steel_sword")
			}
		]
	}
}
```
