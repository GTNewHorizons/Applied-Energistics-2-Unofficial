package appeng.util;

import net.minecraft.world.World;

import com.gtnewhorizon.structurelib.observer.StructureOverlords;

import cpw.mods.fml.common.Loader;

/// Reports blocks written straight into chunk storage to StructureLib's structure observer, which otherwise sees only
/// changes made through `World.setBlock`. Does nothing without a StructureLib that has the observer.
public final class StructureObserverCompat {

    private static final boolean PRESENT = isPresent();

    private StructureObserverCompat() {}

    public static void notifySectionChanged(World world, int cx, int cy, int cz) {
        if (PRESENT) StructureOverlords.notifySectionChanged(world, cx, cy, cz);
    }

    private static boolean isPresent() {
        if (!Loader.isModLoaded("structurelib")) return false;
        try {
            Class.forName(
                    "com.gtnewhorizon.structurelib.observer.StructureOverlords",
                    false,
                    StructureObserverCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
