/*
 * This file is part of Applied Energistics 2. Copyright (c) 2013 - 2015, AlgorithmX2, All rights reserved. Applied
 * Energistics 2 is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General
 * Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any
 * later version. Applied Energistics 2 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General
 * Public License for more details. You should have received a copy of the GNU Lesser General Public License along with
 * Applied Energistics 2. If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.util.item;

import static appeng.util.item.AEFluidStackType.FLUID_STACK_TYPE;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

import appeng.api.config.FuzzyMode;
import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IItemList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public final class FluidList implements IItemList<IAEFluidStack> {

    private final ObjectOpenHashSet<IAEFluidStack> records = new ObjectOpenHashSet<>();

    @Override
    public void add(final IAEFluidStack option) {
        if (option == null) {
            return;
        }

        final IAEFluidStack st = this.getFluidRecord(option);

        if (st != null) {
            st.add(option);
            return;
        }

        final IAEFluidStack opt = option.copy();

        this.putFluidRecord(opt);
    }

    @Override
    public IAEFluidStack findPrecise(final IAEFluidStack fluidStack) {
        if (fluidStack == null) {
            return null;
        }

        return this.getFluidRecord(fluidStack);
    }

    @Override
    public Collection<IAEFluidStack> findFuzzy(final IAEFluidStack filter, final FuzzyMode fuzzy) {
        if (filter == null) {
            return Collections.emptyList();
        }

        IAEFluidStack found = this.findPrecise(filter);
        if (found == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(found);
    }

    @Override
    public boolean isEmpty() {
        return !this.iterator().hasNext();
    }

    @Override
    public void addStorage(final IAEFluidStack option) {
        if (option == null) {
            return;
        }

        final IAEFluidStack st = this.getFluidRecord(option);

        if (st != null) {
            st.incStackSize(option.getStackSize());
            return;
        }

        final IAEFluidStack opt = option.copy();

        this.putFluidRecord(opt);
    }

    /*
     * public synchronized void clean() { Iterator<StackType> i = iterator(); while (i.hasNext()) { StackType AEI =
     * i.next(); if ( !AEI.isMeaningful() ) i.remove(); } }
     */

    @Override
    public void addCrafting(final IAEFluidStack option) {
        if (option == null) {
            return;
        }

        final IAEFluidStack st = this.getFluidRecord(option);

        if (st != null) {
            st.setCraftable(true);
            return;
        }

        final IAEFluidStack opt = option.copy();
        opt.setStackSize(0);
        opt.setCraftable(true);

        this.putFluidRecord(opt);
    }

    @Override
    public void addRequestable(final IAEFluidStack option) {
        if (option == null) {
            return;
        }

        final IAEFluidStack st = this.getFluidRecord(option);

        if (st != null) {
            st.setCountRequestable(st.getCountRequestable() + option.getCountRequestable());
            st.setCountRequestableCrafts(st.getCountRequestableCrafts() + option.getCountRequestableCrafts());
            return;
        }

        final IAEFluidStack opt = option.copy();
        opt.setStackSize(0);
        opt.setCraftable(false);
        opt.setCountRequestable(option.getCountRequestable());
        opt.setCountRequestableCrafts(option.getCountRequestableCrafts());

        this.putFluidRecord(opt);
    }

    @Override
    public IAEFluidStack getFirstItem() {
        for (final IAEFluidStack stackType : this) {
            return stackType;
        }

        return null;
    }

    @Override
    public int size() {
        return this.records.size();
    }

    @Override
    public Iterator<IAEFluidStack> iterator() {
        return new MeaningfulFluidIterator<>(this.records.iterator());
    }

    @Override
    public void resetStatus() {
        for (final IAEFluidStack i : this) {
            i.reset();
        }
    }

    private IAEFluidStack getFluidRecord(final IAEFluidStack fluid) {
        return this.records.get(fluid);
    }

    private void putFluidRecord(final IAEFluidStack fluid) {
        this.records.add(fluid);
    }

    public boolean remove(final IAEFluidStack stack) {
        return stack != null && this.records.remove(stack);
    }

    @Override
    public IAEStackType<IAEFluidStack> getStackType() {
        return FLUID_STACK_TYPE;
    }
}
