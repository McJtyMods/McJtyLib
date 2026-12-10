package mcjty.lib.compat.rrv;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

public final class RrvCompatibility {

    private RrvCompatibility() {
    }

    public static boolean isSupported() {
        return FabricLoader.getInstance().getModContainer("rrv").map(mod -> {
            try {
                return VersionPredicate.parse(">=9.0.3 <10.0.0").test(mod.getMetadata().getVersion());
            } catch (VersionParsingException e) {
                throw new IllegalStateException(e);
            }
        }).orElse(false);
    }
}
