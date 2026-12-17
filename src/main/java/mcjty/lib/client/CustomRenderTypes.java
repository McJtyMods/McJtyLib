package mcjty.lib.client;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class CustomRenderTypes {

    private CustomRenderTypes() { }

    public static final RenderType TRANSLUCENTdup = RenderTypes.translucentMovingBlock();
    public static final RenderType TRANSLUCENT_ADD = RenderTypes.translucentMovingBlock();
    // Fullbright geometry uses maximum light coordinates instead of changing global GL lighting state.
    public static final RenderType TRANSLUCENT_ADD_NOLIGHTMAPS = TRANSLUCENT_ADD;
    public static final RenderType TRANSLUCENT_LIGHTNING_NOLIGHTMAPS = RenderTypes.translucentMovingBlock();
    public static final RenderType OVERLAY_LINES = RenderTypes.LINES_TRANSLUCENT;
    public static final RenderType LINES_LIGHTMAP = RenderTypes.LINES;
    public static final RenderType LINESTRIP = RenderTypes.LINES_TRANSLUCENT;
    public static final RenderType QUADS_NOTEXTURE = RenderTypes.debugQuads();

    public static RenderType translucent() { return TRANSLUCENTdup; }

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        // MC 26.4 uses built-in Vulkan/OIT RenderTypes; custom OitPipelineSet registration was removed.
    }
}
