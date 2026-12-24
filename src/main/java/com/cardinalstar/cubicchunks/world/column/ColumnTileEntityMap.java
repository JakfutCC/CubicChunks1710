/*
 * This file is part of Cubic Chunks Mod, licensed under the MIT License (MIT).
 * Copyright (c) 2015-2021 OpenCubicChunks
 * Copyright (c) 2015-2021 contributors
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package com.cardinalstar.cubicchunks.world.column;

import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Function;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.ChunkPosition;

import org.jetbrains.annotations.NotNull;

import com.cardinalstar.cubicchunks.api.IColumn;
import com.cardinalstar.cubicchunks.api.ICube;
import com.cardinalstar.cubicchunks.util.Coords;

@ParametersAreNonnullByDefault
public class ColumnTileEntityMap implements Map<ChunkPosition, TileEntity> {

    private final IColumn column;

    public ColumnTileEntityMap(IColumn column) {
        this.column = column;
    }

    @Override
    public int size() {
        return column.getLoadedCubes()
            .stream()
            .map(ICube::getTileEntityMap)
            .map(Map::size)
            .reduce(Integer::sum)
            .orElse(0);
    }

    @Override
    public boolean isEmpty() {
        return column.getLoadedCubes()
            .stream()
            .map(ICube::getTileEntityMap)
            .allMatch(Map::isEmpty);
    }

    @Override
    public boolean containsKey(Object o) {
        if (!(o instanceof ChunkPosition pos)) {
            return false;
        }

        int y = Coords.blockToCube(pos.chunkPosY);

        ICube cube = column.getCube(y);

        return cube != null && cube.getTileEntityMap()
            .containsKey(o);
    }

    @Override
    public boolean containsValue(Object o) {
        if (!(o instanceof TileEntity te)) {
            return false;
        }

        ICube cube = column.getLoadedCube(Coords.blockToCube(te.yCoord));

        return cube != null && cube.getTileEntityMap()
            .containsValue(o);
    }

    @Nullable
    @Override
    public TileEntity get(Object o) {
        if (!(o instanceof ChunkPosition pos)) {
            return null;
        }

        int y = Coords.blockToCube(pos.chunkPosY);

        ICube cube = column.getCube(y);

        return cube == null ? null
            : cube.getTileEntityMap()
                .get(o);
    }

    @Override
    public TileEntity put(ChunkPosition chunkPos, TileEntity tileEntity) {
        int y = Coords.blockToCube(chunkPos.chunkPosY);
        ICube cube = column.getCube(y);
        return cube.getTileEntityMap()
            .put(chunkPos, tileEntity);
    }

    @Nullable
    @Override
    public TileEntity remove(Object o) {
        if (!(o instanceof ChunkPosition pos)) {
            return null;
        }

        int y = Coords.blockToCube(pos.chunkPosY);

        ICube cube = column.getCube(y);

        return cube == null ? null
            : cube.getTileEntityMap()
                .remove(o);
    }

    @Override
    public void putAll(Map<? extends ChunkPosition, ? extends TileEntity> map) {
        map.forEach(this::put);
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Set<ChunkPosition> keySet() {
        return new AbstractSet<>() {

            @Override
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return ColumnTileEntityMap.this.containsKey(o);
            }

            @Nonnull
            @Override
            public Iterator<ChunkPosition> iterator() {
                return iterate(Map::keySet);
            }

            @Override
            public boolean remove(Object o) {
                return ColumnTileEntityMap.this.remove(o) != null;
            }

            @Override
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    public @NotNull Collection<TileEntity> values() {
        return new AbstractCollection<>() {

            @Override
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();

            }

            @Override
            public boolean contains(Object o) {
                return ColumnTileEntityMap.this.containsValue(o);
            }

            @Override
            public @NotNull Iterator<TileEntity> iterator() {
                return iterate(Map::values);
            }

            @Override
            public boolean add(TileEntity te) {
                return ColumnTileEntityMap.this.put(keyOf(te), te) == null;
            }

            @Override
            public boolean remove(Object o) {
                if (!(o instanceof TileEntity te)) {
                    return false;
                }
                return ColumnTileEntityMap.this.remove(keyOf(te), te);
            }

            @Override
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    public @NotNull Set<Entry<ChunkPosition, TileEntity>> entrySet() {
        return new AbstractSet<>() {

            @Override
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return o instanceof Entry<?, ?>entry && entry.getValue() != null
                    && entry.getValue()
                        .equals(ColumnTileEntityMap.this.get(entry.getKey()));
            }

            @Nonnull
            @Override
            public Iterator<Entry<ChunkPosition, TileEntity>> iterator() {
                return iterate(Map::entrySet);
            }

            @Override
            public boolean remove(Object o) {
                return contains(o) && ColumnTileEntityMap.this.remove(((Entry<?, ?>) o).getKey()) != null;
            }

            @Override
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }

    private static ChunkPosition keyOf(TileEntity te) {
        return new ChunkPosition(Coords.blockToLocal(te.xCoord), te.yCoord, Coords.blockToLocal(te.zCoord));
    }

    /**
     * Iterates what {@code view} shows of the tile entities in each cube that is loaded now. Works on a copy of the
     * list of loaded cubes, since the loop may load further cubes of this column.
     */
    private <T> Iterator<T> iterate(Function<Map<ChunkPosition, TileEntity>, Collection<T>> view) {
        Iterator<ICube> cubes = new ArrayList<ICube>(column.getLoadedCubes()).iterator();

        return new Iterator<>() {

            private Iterator<T> inCube = Collections.emptyIterator();
            private Iterator<T> last = inCube;

            @Override
            public boolean hasNext() {
                while (!inCube.hasNext() && cubes.hasNext()) {
                    inCube = view.apply(
                        cubes.next()
                            .getTileEntityMap())
                        .iterator();
                }
                return inCube.hasNext();
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                last = inCube;
                return last.next();
            }

            @Override
            public void remove() {
                last.remove();
            }
        };
    }
}
