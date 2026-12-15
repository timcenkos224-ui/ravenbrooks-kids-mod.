package com.example.secretneighboraddon.client;

import com.example.secretneighboraddon.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SLINGSHOT_NUT.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.TRAP_BARRIER.get(), TrapBarrierRenderer::new);
    }

    public static void initClient() {
        generateFallbackTexturesIfMissing();
    }

    private static void generateFallbackTexturesIfMissing() {
        try {
            File gameDir = Minecraft.getInstance().gameDirectory;
            File texDir = new File(gameDir, "secretneighboraddon_generated_textures");
            if (!texDir.exists() && !texDir.mkdirs()) {
                return;
            }

            Map<String, Color> itemColors = Map.of(
                    "braves_bat", new Color(180, 110, 50),
                    "scouts_slingshot", new Color(135, 80, 35),
                    "slingshot_nut", new Color(140, 145, 155),
                    "leaders_whistle", new Color(230, 190, 40),
                    "enzos_camera", new Color(60, 65, 75),
                    "gear", new Color(165, 175, 190),
                    "ivans_tablet", new Color(55, 140, 195),
                    "delroys_backpack", new Color(150, 95, 45)
            );

            for (Map.Entry<String, Color> entry : itemColors.entrySet()) {
                File out = new File(texDir, entry.getKey() + ".png");
                if (!out.exists()) {
                    BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = img.createGraphics();
                    g.setColor(entry.getValue());
                    g.fillRect(2, 2, 12, 12);
                    g.setColor(entry.getValue().brighter());
                    g.drawRect(2, 2, 11, 11);
                    g.dispose();
                    ImageIO.write(img, "PNG", out);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static class TrapBarrierRenderer extends EntityRenderer<com.example.secretneighboraddon.entity.TrapBarrierEntity> {
        public TrapBarrierRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(com.example.secretneighboraddon.entity.TrapBarrierEntity entity) {
            return new ResourceLocation("minecraft", "textures/block/iron_bars.png");
        }
    }
}
