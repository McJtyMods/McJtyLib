package mcjty.lib.compat.rrv;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import cc.cassian.rrv.api.event.OverlayManagementEvents;
import cc.cassian.rrv.common.overlay.BlockingGuiComponent;
import mcjty.lib.McJtyLib;
import mcjty.lib.gui.GenericGuiContainer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class McJtyLibRrvPlugin implements ReliableRecipeViewerClientPlugin {

    private static final String EXCLUSION_PREFIX = "gui_window/";

    @Override
    public void onIntegrationInitialize() {
        if (!RrvCompatibility.isSupported()) {
            return;
        }
        OverlayManagementEvents.registerExclusionArea((screen, manager, partialTicks) -> {
            List<Rect2i> bounds = screen instanceof GenericGuiContainer<?, ?> gui ? gui.getExtraWindowBounds() : List.of();
            Set<Identifier> current = new HashSet<>();
            for (int i = 0; i < bounds.size(); i++) {
                Rect2i rectangle = bounds.get(i);
                if (rectangle.getWidth() > 0 && rectangle.getHeight() > 0) {
                    Identifier id = Identifier.fromNamespaceAndPath(McJtyLib.MODID, EXCLUSION_PREFIX + i);
                    current.add(id);
                    var area = new BlockingGuiComponent(id, rectangle);
                    if (!manager.exclusionAreas().contains(area)) {
                        manager.setExclusionArea(area);
                    }
                }
            }
            boolean stale = manager.exclusionAreas().stream().map(BlockingGuiComponent::id)
                    .anyMatch(id -> isWindow(id) && !current.contains(id));
            if (stale) {
                manager.removeExclusionArea(id -> isWindow(id) && !current.contains(id), true);
            }
        });
    }

    private static boolean isWindow(Identifier id) {
        return id.getNamespace().equals(McJtyLib.MODID) && id.getPath().startsWith(EXCLUSION_PREFIX);
    }
}
