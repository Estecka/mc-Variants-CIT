package fr.estecka.variantscit;

import org.junit.jupiter.api.Test;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.LlamaDecorLayer;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.layers.WolfArmorLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer.TrimTextureKey;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.server.packs.resources.ReloadableResourceManager;

public class MixinInjectTest
{
	@Test
	@SuppressWarnings("unused")
	public void MixinInjectAll(){
		Class<?> clazz;
		clazz = ClientLevel.class;
		clazz = EquipmentLayerRenderer.class;
		clazz = TrimTextureKey.class;
		clazz = PalettedTextureManager.class;
		clazz = HumanoidArmorLayer.class;
		clazz = CapeLayer.class;
		clazz = WingsLayer.class;
		clazz = SimpleEquipmentLayer.class;
		clazz = LlamaDecorLayer.class;
		clazz = WolfArmorLayer.class;
		clazz = ItemModelResolver.class;
		clazz = ReloadableResourceManager.class;
		clazz = Minecraft.class;
	}
}
