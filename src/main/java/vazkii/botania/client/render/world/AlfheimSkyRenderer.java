package vazkii.botania.client.render.world;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.common.MinecraftForge;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import vazkii.botania.api.RLUtils;
import vazkii.botania.client.core.handler.ClientTickHandler;
import vazkii.botania.common.alfheim.Alfheim;

import java.util.Random;

/** 亚尔夫海姆的玻璃花园天空，沿用主世界的雾色和云层。 */
public final class AlfheimSkyRenderer extends DimensionSpecialEffects.OverworldEffects {

    private static final ResourceLocation SUN = ResourceLocation.tryParse("minecraft:textures/environment/sun.png");
    private static final ResourceLocation MOON = ResourceLocation.tryParse("minecraft:textures/environment/moon_phases.png");
    private VertexBuffer stars;

    private static final ResourceLocation SKY = RLUtils.bot("textures/misc/skybox.png");
    private static final ResourceLocation RAINBOW = RLUtils.bot("textures/misc/rainbow.png");
    private static final float[] SIZES = { 20, 12, 15, 25, 10, 40 };
    private static final ResourceLocation[] PLANETS = new ResourceLocation[SIZES.length];
    private static final Quaternionf[] ROTATIONS = {
            new Quaternionf().rotateAxis((float) Math.toRadians(90), 0.5F, 0.5F, 0),
            Axis.XP.rotationDegrees(70), Axis.ZP.rotationDegrees(120),
            new Quaternionf().rotateAxis((float) Math.toRadians(80), 1, 0, 1),
            Axis.ZP.rotationDegrees(100),
            new Quaternionf().rotateAxis((float) Math.toRadians(-60), 1, 0, 0.5F)
    };
    private static final Vector3f[] WHITE_RAYS = ribbonPoints(20, 10);
    private static final Vector3f[] RED_RAYS = ribbonPoints(20, 14);
    private static final Vector3f[] GREEN_RAYS = ribbonPoints(20, 6);
    private static final Vector3f[] RAINBOW_POINTS = ribbonPoints(10, 0);
    private static int rainbowDay = Integer.MIN_VALUE;
    private static final Quaternionf RAINBOW_ROTATION = new Quaternionf();

    static {
        for (int i = 0; i < PLANETS.length; i++) PLANETS[i] = RLUtils.bot("textures/misc/planet" + i + ".png");
    }

    private AlfheimSkyRenderer() {}

    public static void register(RegisterDimensionSpecialEffectsEvent event) {
        var effects = new AlfheimSkyRenderer();
        event.register(Alfheim.DIMENSION.location(), effects);
        MinecraftForge.EVENT_BUS.addListener(effects::onLogout);
    }

    private void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (stars != null) {
            stars.close();
            stars = null;
        }
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack pose, Camera camera,
                             Matrix4f projection, boolean isFoggy, Runnable setupFog) {
        FogType fluid = camera.getFluidInCamera();
        if (isFoggy || fluid == FogType.LAVA || fluid == FogType.POWDER_SNOW ||
                camera.getEntity() instanceof LivingEntity entity && (entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS))) {
            return false;
        }
        setupFog.run();
        FogRenderer.levelFogColor();
        RenderSystem.depthMask(false);
        var sky = level.getSkyColor(camera.getPosition(), partialTick);
        RenderSystem.setShaderColor((float) sky.x, (float) sky.y, (float) sky.z, 1);
        drawSkyPlane(pose.last().pose(), 16);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float angle = level.getTimeOfDay(partialTick);
        float[] sunrise = getSunriseColor(angle, partialTick);
        if (sunrise != null) drawSunrise(pose, sunrise, level.getSunAngle(partialTick));

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        renderExtra(pose, level, partialTick);
        pose.mulPose(Axis.XP.rotationDegrees(angle * 360));
        drawBody(pose.last().pose(), SUN, 60, 100, 0, 0, 1, 1);
        int phase = level.getMoonPhase();
        float u = phase % 4 * 0.25F;
        float v = phase / 4 * 0.5F;
        drawBody(pose.last().pose(), MOON, 60, -100, u + 0.25F, v + 0.5F, u, v);
        renderStars(pose, projection, level, partialTick, setupFog);
        pose.popPose();

        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        if (camera.getPosition().y < level.getLevelData().getHorizonHeight(level)) {
            RenderSystem.setShaderColor(0, 0, 0, 1);
            drawSkyPlane(pose.last().pose(), -4);
        }
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.depthMask(true);
        return true;
    }

    private static void drawSkyPlane(Matrix4f matrix, float height) {
        RenderSystem.setShader(GameRenderer::getPositionShader);
        var tessellator = Tesselator.getInstance();
        var buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        buffer.vertex(matrix, 0, height, 0).endVertex();
        for (int i = 0; i <= 8; i++) {
            double angle = i * Math.PI / 4;
            buffer.vertex(matrix, Math.copySign(512F, height) * (float) Math.cos(angle), height, 512 * (float) Math.sin(angle)).endVertex();
        }
        tessellator.end();
    }

    private static void drawSunrise(PoseStack pose, float[] color, float angle) {
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.mulPose(Axis.ZP.rotationDegrees(Math.sin(angle) < 0 ? 270 : 90));
        var matrix = pose.last().pose();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var tessellator = Tesselator.getInstance();
        var buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        buffer.vertex(matrix, 0, 100, 0).color(color[0], color[1], color[2], color[3]).endVertex();
        for (int i = 0; i <= 16; i++) {
            float x = (float) Math.sin(i * Math.PI / 8);
            float y = (float) Math.cos(i * Math.PI / 8);
            buffer.vertex(matrix, x * 120, y * 120, -y * 40 * color[3]).color(color[0], color[1], color[2], 0).endVertex();
        }
        tessellator.end();
        pose.popPose();
    }

    private static void drawBody(Matrix4f matrix, ResourceLocation texture, float size, float height, float u0, float v0, float u1, float v1) {
        RenderSystem.setShaderTexture(0, texture);
        float z = Math.copySign(size, height);
        var tessellator = Tesselator.getInstance();
        var buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, -size, height, -z).uv(u0, v0).endVertex();
        buffer.vertex(matrix, size, height, -z).uv(u1, v0).endVertex();
        buffer.vertex(matrix, size, height, z).uv(u1, v1).endVertex();
        buffer.vertex(matrix, -size, height, z).uv(u0, v1).endVertex();
        tessellator.end();
    }

    private static void renderExtra(PoseStack pose, ClientLevel level, float partialTick) {
        float time = ClientTickHandler.ticksInGame + partialTick;
        float angle = level.getTimeOfDay(partialTick);
        float night = Math.min(angle, 1 - angle);
        float rays = Math.max(0, night - 0.3F) * (1 - level.getRainLevel(partialTick));
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, Math.max(0.1F, rays) * 4);
        pose.pushPose();
        for (int i = 0; i < PLANETS.length; i++) {
            pose.mulPose(ROTATIONS[i]);
            drawBody(pose.last().pose(), PLANETS[i], SIZES[i], 100, 0, 0, 1, 1);
        }
        pose.popPose();

        if (rays > 0) {
            RenderSystem.setShaderTexture(0, SKY);
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            pose.pushPose();
            pose.translate(0, -1, 0);
            pose.mulPose(Axis.XP.rotationDegrees(220));
            RenderSystem.setShaderColor(1, 1, 1, rays);
            ribbon(pose, WHITE_RAYS, time * 0.4F);
            pose.mulPose(Axis.XP.rotationDegrees(20));
            RenderSystem.setShaderColor(1, 0.4F, 0.4F, rays);
            ribbon(pose, RED_RAYS, time * 0.08F);
            pose.mulPose(Axis.XP.rotationDegrees(50));
            RenderSystem.setShaderColor(0.4F, 1, 0.7F, rays);
            ribbon(pose, GREEN_RAYS, time * 0.8F);
            pose.popPose();
        }

        if (night < 0.25F) {
            int day = (int) ((level.getDayTime() + 1000) / 24000);
            if (day != rainbowDay) {
                Random random = new Random(day * 255);
                RAINBOW_ROTATION.rotationY(random.nextFloat() * (float) (2 * Math.PI)).rotateZ(random.nextFloat() * (float) (2 * Math.PI));
                rainbowDay = day;
            }
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderTexture(0, RAINBOW);
            RenderSystem.setShaderColor(1, 1, 1, 0.25F - night);
            pose.pushPose();
            pose.mulPose(RAINBOW_ROTATION);
            ribbon(pose, RAINBOW_POINTS, 0);
            pose.popPose();
        }
        RenderSystem.setShaderColor(1, 1, 1, 1 - level.getRainLevel(partialTick));
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
    }

    /** 每圈 45 个四边形，首尾重合但纹理坐标相差一整圈。 */
    private static Vector3f[] ribbonPoints(int radius, int waves) {
        var points = new Vector3f[46];
        for (int i = 0; i < points.length; i++) {
            int step = 2 * i - 1;
            double angle = Math.toRadians(step * 4);
            points[i] = new Vector3f((float) Math.cos(angle) * radius, (float) Math.sin(Math.PI * waves / 90 * step),
                    (float) Math.sin(angle) * radius);
        }
        return points;
    }

    private static void ribbon(PoseStack pose, Vector3f[] points, float rotation) {
        // 原版逐层叠加自转，环上的纹理滚动只作用于当前一层。
        float angle = (float) Math.toRadians(rotation);
        pose.last().pose().rotateY(angle * 0.25F);
        pose.pushPose();
        Matrix4f matrix = pose.last().pose().rotateY(-angle);
        var tessellator = Tesselator.getInstance();
        var buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < points.length - 1; i++) {
            var a = points[i];
            var b = points[i + 1];
            float u = (i * 8 - 4 + rotation) / 360;
            float next = (i * 8 + 4 + rotation) / 360;
            buffer.vertex(matrix, a.x, a.y + 2, a.z).uv(u, 1).endVertex();
            buffer.vertex(matrix, a.x, a.y, a.z).uv(u, 0).endVertex();
            buffer.vertex(matrix, b.x, b.y, b.z).uv(next, 0).endVertex();
            buffer.vertex(matrix, b.x, b.y + 2, b.z).uv(next, 1).endVertex();
        }
        tessellator.end();
        pose.popPose();
    }

    private static VertexBuffer createStars() {
        var random = new Random(10842L);
        var buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        var direction = new Vector3f();
        var corner = new Vector3f();
        var rotation = new Quaternionf();
        for (int i = 0; i < 1500; i++) {
            direction.set(random.nextFloat() * 2 - 1, random.nextFloat() * 2 - 1, random.nextFloat() * 2 - 1);
            float size = 0.15F + random.nextFloat() * 0.1F;
            float distance = direction.lengthSquared();
            if (distance <= 0.01F || distance >= 1) continue;
            direction.normalize();
            rotation.rotationTo(0, 0, 1, direction.x, direction.y, direction.z).rotateZ((float) (random.nextDouble() * 2 * Math.PI));
            for (int n = 0; n < 4; n++) {
                corner.set(n < 2 ? -size : size, n == 0 || n == 3 ? -size : size, 100).rotate(rotation);
                buffer.vertex(corner.x, corner.y, corner.z).endVertex();
            }
        }
        var result = new VertexBuffer(VertexBuffer.Usage.STATIC);
        result.bind();
        result.upload(buffer.end());
        VertexBuffer.unbind();
        return result;
    }

    private void renderStars(PoseStack pose, Matrix4f projection, ClientLevel level, float partialTick, Runnable resetFog) {
        float angle = level.getTimeOfDay(partialTick);
        float alpha = (1 - level.getRainLevel(partialTick)) * Math.max(0.1F, Math.min(angle, 1 - angle) * 2);
        if (alpha <= 0) return;
        if (stars == null) stars = createStars();
        float time = (ClientTickHandler.ticksInGame + partialTick + 2000) * 0.005F;
        FogRenderer.setupNoFog();
        stars.bind();
        for (int i = 0; i < 6; i++) {
            float opacity = i < 3 ? alpha : alpha * 0.25F;
            int color = i % 3;
            switch (color) {
                case 0 -> RenderSystem.setShaderColor(1, 1, 1, opacity);
                case 1 -> RenderSystem.setShaderColor(0.5F, 1, 1, opacity);
                case 2 -> RenderSystem.setShaderColor(1, 0.75F, 0.75F, opacity);
            }
            pose.pushPose();
            pose.mulPose((i < 3 ? Axis.YP : Axis.ZP).rotationDegrees(time * (color == 0 ? 3 : color)));
            stars.drawWithShader(pose.last().pose(), projection, GameRenderer.getPositionShader());
            pose.popPose();
        }
        float brightness = level.getStarBrightness(partialTick) * (1 - level.getRainLevel(partialTick));
        if (brightness > 0) {
            RenderSystem.setShaderColor(brightness, brightness, brightness, brightness);
            stars.drawWithShader(pose.last().pose(), projection, GameRenderer.getPositionShader());
        }
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        resetFog.run();
    }
}
