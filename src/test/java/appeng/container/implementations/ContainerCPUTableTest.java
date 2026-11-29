package appeng.container.implementations;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

import appeng.api.config.CPUSortBy;
import appeng.api.config.SortDir;

public class ContainerCPUTableTest {

    @Test
    public void prioritySortPutsHighestPriorityFirstAndBreaksTiesByName() {
        final List<CraftingCPUStatus> cpus = cpus();

        cpus.sort(ContainerCPUTable.getComparatorFor(CPUSortBy.PRIORITY, SortDir.ASCENDING));

        assertEquals(Arrays.asList(2, 4, 5, 1, 3), serials(cpus));
    }

    @Test
    public void prioritySortDescendingIsTheReverse() {
        final List<CraftingCPUStatus> cpus = cpus();

        cpus.sort(ContainerCPUTable.getComparatorFor(CPUSortBy.PRIORITY, SortDir.DESCENDING));

        assertEquals(Arrays.asList(3, 1, 5, 4, 2), serials(cpus));
    }

    private static List<CraftingCPUStatus> cpus() {
        return new ArrayList<>(
                Arrays.asList(
                        cpu(1, "Alpha", 0),
                        cpu(2, "Beta", 5),
                        cpu(3, "Charlie", -3),
                        cpu(4, "Delta", 5),
                        cpu(5, "", 5)));
    }

    private static CraftingCPUStatus cpu(int serial, String name, int priority) {
        final NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("serial", serial);
        tag.setString("name", name);
        tag.setInteger("priority", priority);
        return new CraftingCPUStatus(tag);
    }

    private static List<Integer> serials(List<CraftingCPUStatus> cpus) {
        final List<Integer> serials = new ArrayList<>();
        for (CraftingCPUStatus cpu : cpus) {
            serials.add(cpu.getSerial());
        }
        return serials;
    }
}
