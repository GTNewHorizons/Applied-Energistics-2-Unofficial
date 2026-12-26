package appeng.test.util.inv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import org.junit.jupiter.api.Test;

import appeng.api.config.InsertionMode;
import appeng.util.inv.AdaptorIInventory;

public class AdaptorIInventoryFunctionalTest {

    private static final Item ITEM = new Item();

    private static ItemStack stackWithNbt(int size) {
        ItemStack stack = new ItemStack(ITEM, size);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        list.appendTag(new NBTTagString("a"));
        tag.setTag("list", list);
        stack.setTagCompound(tag);
        return stack;
    }

    @Test
    public void fillsPartialSlotsThenEmptySlotsWithoutTouchingInput() {
        TestInventory inv = new TestInventory(4, 64);
        inv.slots[1] = stackWithNbt(60);
        inv.slots[3] = new ItemStack(ITEM, 10);
        ItemStack input = stackWithNbt(100);

        ItemStack rest = new AdaptorIInventory(inv).addItems(input);

        assertNull(rest);
        assertEquals(100, input.stackSize);
        assertEquals(64, inv.slots[0].stackSize);
        assertEquals(64, inv.slots[1].stackSize);
        assertEquals(32, inv.slots[2].stackSize);
        assertEquals(10, inv.slots[3].stackSize);
        assertNotSame(input.getTagCompound(), inv.slots[0].getTagCompound());
        assertNotSame(inv.slots[0], inv.slots[2]);
        assertEquals(input.getTagCompound(), inv.slots[2].getTagCompound());
    }

    @Test
    public void checksSlotsWithBoundedSizeAndReturnsLeftover() {
        TestInventory inv = new TestInventory(3, 64);
        inv.slots[0] = new ItemStack(ITEM, 1);
        inv.slots[2] = stackWithNbt(64);
        ItemStack input = stackWithNbt(200);

        ItemStack rest = new AdaptorIInventory(inv).addItems(input);

        assertEquals(136, rest.stackSize);
        assertEquals(input.getTagCompound(), rest.getTagCompound());
        assertNotSame(input, rest);
        assertEquals(Arrays.asList(64, 64, 64), inv.checkedSizes);
        // one reused probe for slots 0 and 1, stored in slot 1; a fresh one for slot 2
        assertEquals(2, inv.checkedStacks.size());
        assertSame(inv.slots[1], inv.checkedOrder.get(1));
    }

    @Test
    public void simulateChangesNothingAndUsesOneProbe() {
        TestInventory inv = new TestInventory(5, 64);
        inv.slots[4] = stackWithNbt(30);
        ItemStack input = stackWithNbt(300);

        ItemStack rest = new AdaptorIInventory(inv).simulateAdd(input);

        assertEquals(300 - 4 * 64 - 34, rest.stackSize);
        assertEquals(1, inv.checkedStacks.size());
        assertEquals(0, inv.dirtyCount);
        assertNull(inv.slots[0]);
        assertEquals(30, inv.slots[4].stackSize);
        assertEquals(300, input.stackSize);
    }

    @Test
    public void onlyEmptySkipsPartialSlots() {
        TestInventory inv = new TestInventory(3, 64);
        inv.slots[0] = stackWithNbt(10);
        ItemStack input = stackWithNbt(200);

        ItemStack rest = new AdaptorIInventory(inv).addItems(input, InsertionMode.ONLY_EMPTY);

        assertEquals(72, rest.stackSize);
        assertEquals(10, inv.slots[0].stackSize);
        assertEquals(64, inv.slots[1].stackSize);
        assertEquals(64, inv.slots[2].stackSize);
        assertEquals(2, inv.dirtyCount);
    }

    @Test
    public void preferEmptyFillsEmptySlotsFirst() {
        TestInventory inv = new TestInventory(2, 64);
        inv.slots[0] = stackWithNbt(10);
        ItemStack input = stackWithNbt(70);

        ItemStack rest = new AdaptorIInventory(inv).addItems(input, InsertionMode.PREFER_EMPTY);

        assertNull(rest);
        assertEquals(64, inv.slots[1].stackSize);
        assertEquals(16, inv.slots[0].stackSize);
    }

    @Test
    public void respectsSlotValidity() {
        TestInventory inv = new TestInventory(3, 64);
        inv.rejectedSlot = 0;
        ItemStack input = stackWithNbt(10);

        assertNull(new AdaptorIInventory(inv).addItems(input));
        assertNull(inv.slots[0]);
        assertEquals(10, inv.slots[1].stackSize);
    }

    private static final class TestInventory implements IInventory {

        final ItemStack[] slots;
        final int limit;
        final List<Integer> checkedSizes = new ArrayList<>();
        final List<ItemStack> checkedOrder = new ArrayList<>();
        final Set<ItemStack> checkedStacks = Collections.newSetFromMap(new IdentityHashMap<>());
        int rejectedSlot = -1;
        int dirtyCount;

        TestInventory(int size, int limit) {
            this.slots = new ItemStack[size];
            this.limit = limit;
        }

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            checkedSizes.add(stack.stackSize);
            checkedOrder.add(stack);
            checkedStacks.add(stack);
            return slot != rejectedSlot && stack.stackSize <= limit;
        }

        @Override
        public int getSizeInventory() {
            return slots.length;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slots[slot];
        }

        @Override
        public ItemStack decrStackSize(int slot, int amount) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int slot) {
            return null;
        }

        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {
            slots[slot] = stack;
        }

        @Override
        public String getInventoryName() {
            return "test";
        }

        @Override
        public boolean hasCustomInventoryName() {
            return false;
        }

        @Override
        public int getInventoryStackLimit() {
            return limit;
        }

        @Override
        public void markDirty() {
            dirtyCount++;
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            return true;
        }

        @Override
        public void openInventory() {}

        @Override
        public void closeInventory() {}
    }
}
