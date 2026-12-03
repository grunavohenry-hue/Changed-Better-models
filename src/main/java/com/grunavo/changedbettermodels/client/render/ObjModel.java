package com.grunavo.changedbettermodels.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ObjModel {

    public static class MeshPart {
        public final String name;
        public final List<Vertex> vertices = new ArrayList<>();

        public MeshPart(String name) {
            this.name = name;
        }

        public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight) {
            PoseStack.Pose pose = poseStack.last();
            Matrix4f poseMatrix = pose.pose();
            Matrix3f normalMatrix = pose.normal();

            for (Vertex v : vertices) {
                Vector3f normal = new Vector3f(v.nx, v.ny, v.nz);
                normal.transform(normalMatrix);
                float lengthSq = normal.x() * normal.x() + normal.y() * normal.y() + normal.z() * normal.z();
                if (lengthSq > 0.0F) {
                    normal.normalize();
                }

                consumer.vertex(poseMatrix, v.x, v.y, v.z)
                        .color(255, 255, 255, 255)
                        .uv(v.u, v.v)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(packedLight)
                        .normal(normal.x(), normal.y(), normal.z())
                        .endVertex();
            }
        }
    }

    public static class Vertex {
        public final float x, y, z, u, v, nx, ny, nz;

        public Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.u = u;
            this.v = v;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }
    }

    private final Map<String, MeshPart> parts = new LinkedHashMap<>();

    public MeshPart getPart(String name) {
        return parts.get(name);
    }

    public Collection<MeshPart> getAllParts() {
        return parts.values();
    }

    public static ObjModel load(ResourceLocation location) {
        ObjModel model = new ObjModel();
        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();

        MeshPart currentPart = new MeshPart("root");
        model.parts.put("root", currentPart);

        try {
            InputStream stream = Minecraft.getInstance().getResourceManager().open(location);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    String[] tokens = line.split("\\s+");
                    switch (tokens[0]) {
                        case "o":
                        case "g":
                            String partName = tokens.length > 1 ? tokens[1] : "unnamed";
                            currentPart = model.parts.computeIfAbsent(partName, MeshPart::new);
                            break;

                        case "v":
                            positions.add(new float[]{
                                    Float.parseFloat(tokens[1]),
                                    Float.parseFloat(tokens[2]),
                                    Float.parseFloat(tokens[3])
                            });
                            break;

                        case "vt":
                            uvs.add(new float[]{
                                    Float.parseFloat(tokens[1]),
                                    1.0F - Float.parseFloat(tokens[2])
                            });
                            break;

                        case "vn":
                            normals.add(new float[]{
                                    Float.parseFloat(tokens[1]),
                                    Float.parseFloat(tokens[2]),
                                    Float.parseFloat(tokens[3])
                            });
                            break;

                        case "f":
                            List<Vertex> faceVertices = new ArrayList<>();
                            for (int i = 1; i < tokens.length; i++) {
                                faceVertices.add(parseFaceVertex(tokens[i], positions, uvs, normals));
                            }
                            for (int i = 1; i < faceVertices.size() - 1; i++) {
                                currentPart.vertices.add(faceVertices.get(0));
                                currentPart.vertices.add(faceVertices.get(i));
                                currentPart.vertices.add(faceVertices.get(i + 1));
                            }
                            break;
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao carregar modelo OBJ: " + location, e);
        }

        if (model.parts.get("root").vertices.isEmpty() && model.parts.size() > 1) {
            model.parts.remove("root");
        }

        return model;
    }

    private static Vertex parseFaceVertex(String token, List<float[]> pos, List<float[]> uvs, List<float[]> norms) {
        String[] indices = token.split("/");
        int vIdx = Integer.parseInt(indices[0]);
        vIdx = vIdx < 0 ? pos.size() + vIdx : vIdx - 1;
        float[] p = pos.get(vIdx);

        float u = 0.0F;
        float v = 0.0F;
        if (indices.length > 1 && !indices[1].isEmpty()) {
            int vtIdx = Integer.parseInt(indices[1]);
            vtIdx = vtIdx < 0 ? uvs.size() + vtIdx : vtIdx - 1;
            float[] uv = uvs.get(vtIdx);
            u = uv[0];
            v = uv[1];
        }

        float nx = 0.0F;
        float ny = 1.0F;
        float nz = 0.0F;
        if (indices.length > 2 && !indices[2].isEmpty()) {
            int vnIdx = Integer.parseInt(indices[2]);
            vnIdx = vnIdx < 0 ? norms.size() + vnIdx : vnIdx - 1;
            float[] n = norms.get(vnIdx);
            nx = n[0];
            ny = n[1];
            nz = n[2];
        }

        return new Vertex(p[0], p[1], p[2], u, v, nx, ny, nz);
    }
}
