package com.example.tinybackport;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipFile;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;

// Fetches textures from Mojang's own servers onto the player's computer; the mod ships none
public class TinyBackportClient implements ClientModInitializer {
    private static final String TEXTURE = "textures/block/golden_dandelion.png";

    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlock(TinyBackport.GOLDEN_DANDELION, ChunkSectionLayer.CUTOUT);
        Path pack = FabricLoader.getInstance().getGameDir().resolve("resourcepacks/TinyBackportAssets");
        if (!Files.exists(pack.resolve("pack.mcmeta"))) {
            new Thread(() -> download(pack), "TinyBackport download").start();
        }
    }

    private static void download(Path pack) {
        try {
            String versionUrl = null;
            for (JsonElement v : json("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").getAsJsonArray("versions")) {
                if (v.getAsJsonObject().get("id").getAsString().equals("26.1")) {
                    versionUrl = v.getAsJsonObject().get("url").getAsString();
                }
            }
            if (versionUrl == null) throw new IOException("26.1 not found");
            String jarUrl = json(versionUrl).getAsJsonObject("downloads").getAsJsonObject("client").get("url").getAsString();

            Path jar = Files.createTempFile("mc-26.1", ".jar");
            try (InputStream in = URI.create(jarUrl).toURL().openStream()) {
                Files.copy(in, jar, StandardCopyOption.REPLACE_EXISTING);
            }
            Path out = pack.resolve("assets/tinybackport/" + TEXTURE);
            Files.createDirectories(out.getParent());
            try (ZipFile zip = new ZipFile(jar.toFile());
                 InputStream in = zip.getInputStream(zip.getEntry("assets/minecraft/" + TEXTURE))) {
                Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"Tiny Backport textures\",\"min_format\":75,\"max_format\":75}}");
            Files.delete(jar);
        } catch (Exception e) {
            System.err.println("[Tiny Backport] Texture download failed: " + e);
        }
    }

    private static JsonObject json(String url) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(URI.create(url).toURL().openStream())) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
