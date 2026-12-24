package com.cardinalstar.cubicchunks.util.world;

import java.util.ArrayList;

import net.minecraft.world.NextTickListEntry;

import com.cardinalstar.cubicchunks.util.CubePos;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

/**
 * The scheduled block ticks by the cube they were scheduled in. Entries are compared by identity, since their position,
 * and with it their hash, may change while they wait: ForgeRelocation moves the ticks of the blocks it moves.
 */
public class CubeSplitTicks {

    private final Object2ObjectOpenHashMap<CubePos, ReferenceOpenHashSet<NextTickListEntry>> byCube = new Object2ObjectOpenHashMap<>();

    public ReferenceOpenHashSet<NextTickListEntry> getForCube(CubePos coords) {
        return byCube.get(coords);
    }

    public void remove(NextTickListEntry entry) {
        if (remove(CubePos.fromBlockCoords(entry.xCoord, entry.yCoord, entry.zCoord), entry)) return;

        // moved after it was added
        for (CubePos pos : new ArrayList<>(byCube.keySet())) {
            if (remove(pos, entry)) return;
        }
    }

    private boolean remove(CubePos pos, NextTickListEntry entry) {
        ReferenceOpenHashSet<NextTickListEntry> set = byCube.get(pos);
        if (set == null || !set.remove(entry)) return false;
        if (set.isEmpty()) {
            byCube.remove(pos);
        }
        return true;
    }

    public boolean add(NextTickListEntry entry) {
        CubePos pos = CubePos.fromBlockCoords(entry.xCoord, entry.yCoord, entry.zCoord);
        return byCube.computeIfAbsent(pos, x -> new ReferenceOpenHashSet<>())
            .add(entry);
    }
}
