package dev.nightshade.client.module.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class WorldLines {
    private WorldLines() { }
    public static void line(MultiBufferSource buffers, double x1, double y1, double z1,
                            double x2, double y2, double z2, int color, float width) {
        VertexConsumer out = buffers.getBuffer(RenderTypes.LINES);
        out.addVertex((float) x1, (float) y1, (float) z1).setColor(color).setLineWidth(width);
        out.addVertex((float) x2, (float) y2, (float) z2).setColor(color).setLineWidth(width);
    }
    public static void box(MultiBufferSource buffers, double minX, double minY, double minZ,
                           double maxX, double maxY, double maxZ, int color, float width) {
        line(buffers,minX,minY,minZ,maxX,minY,minZ,color,width); line(buffers,minX,minY,maxZ,maxX,minY,maxZ,color,width);
        line(buffers,minX,maxY,minZ,maxX,maxY,minZ,color,width); line(buffers,minX,maxY,maxZ,maxX,maxY,maxZ,color,width);
        line(buffers,minX,minY,minZ,minX,maxY,minZ,color,width); line(buffers,maxX,minY,minZ,maxX,maxY,minZ,color,width);
        line(buffers,minX,minY,maxZ,minX,maxY,maxZ,color,width); line(buffers,maxX,minY,maxZ,maxX,maxY,maxZ,color,width);
        line(buffers,minX,minY,minZ,minX,minY,maxZ,color,width); line(buffers,maxX,minY,minZ,maxX,minY,maxZ,color,width);
        line(buffers,minX,maxY,minZ,minX,maxY,maxZ,color,width); line(buffers,maxX,maxY,minZ,maxX,maxY,maxZ,color,width);
    }
}
