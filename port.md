# Breaking Changes
## 1.21
Initial Release

## 1.21.2
- A `BakedModelManager` was moved from `ItemModels` to `ItemRenderer`
- (FAPI) `onInitializeModelLoader` renamed to `initalize`
### Possibly backward compatible:
- `JsonUnbakedModel::deserialize(String)` was removed. The `(Reader)` overload sill exists.
- (Yarn?) `ModelLoader` moved to `ModelBaker`, multiple internals renammed.

## 1.21.5
- `NbtCompound::getXXXX` methods now return optionals instead of nullables. A new overload with fallback can be used to avoid Optional instantiations.
- `NbtElement::asString` no longer works on non-string, and is now wrapped in an optional.
- The structures of Goat Horn and Music Disc components have changed, now using Lazy Registry Entries.
- `Text` components are no longer stored in stringified form.
- `EquippableComponent` takes new field.
- `HorseArmorFeatureRenderer` was replaced with `SaddleFeatureRenderer`
### Backward compatible
- `SelectItemModelProperty` interface now requires a `valueCodec` function

## 1.21.6
- `ItemAsset.Property::new` takes an extra argument
- `EquippableComponent` takes new fields.

## 1.21.9
- The signature of `BakedModelManager::reload` has changed. The `ResourceManager` passed as argument is now wrapped into another data type.
- `PackResourceMetadata::new` takes a different set of parameters for the range.
- `RangeSelectItemModelProperty::get` now takes a `ItemOwner` instead of a `LivingEntity`
### Backward compatible:
- `NbtComponent::getNbt` was removed. use `copyNbt`, or create an accessor.

## 1.21.11
### Backward compatible:
- `ItemAsset.Properties::new` takes another parameter. Use the statically available `DEFAULT` instead.

## 26.1
- Mojmapocalypse
- `ItemArgument::getItem` now returns a holder.

## 26.3
- Coloured trim textures no longer require an atlas. Instead they require an mcmeta file with the palette key.
- `TrimSpriteKey` renamed to `TrimTextureKey`
- `ResourcesSupplier::openPrimary` renamed to `ResourcesSupplier::openMetadata`
- `ResourcesSupplier::openFull` renamed to `ResourcesSupplier::openResource`

## 26.4
- `SharedSuggestionProvider` was renamed to `SuggestionContext`.
- `ItemArgument` no longer requires a `CommandBuildContext` to construct.
- `EquipmentLayerRenderer::renderLayers` now returns an int.
- The `ID_MAPPER` of item-state properties was replaced with a regular `Registry`.
