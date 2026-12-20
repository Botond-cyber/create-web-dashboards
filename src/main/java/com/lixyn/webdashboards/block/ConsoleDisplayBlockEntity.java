package com.lixyn.webdashboards.block;

import com.lixyn.webdashboards.core.ExporterSnapshot;
import com.lixyn.webdashboards.core.Position;
import com.lixyn.webdashboards.display.ConsoleDisplayTarget;
import com.lixyn.webdashboards.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ConsoleDisplayBlockEntity extends BlockEntity {
    private UUID id;
    private String label = "Exporter";
    private String group;
    private List<String> lines = new ArrayList<>();
    private long updatedAt;

    public ConsoleDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.CONSOLE_DISPLAY_BLOCK_ENTITY.get(), pos, state);
    }

    public UUID getId() {
        return this.id;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.id != null) {
            tag.putUUID("exporter_id", this.id);
        }
        tag.putString("label", this.label);
        if (this.group != null) {
            tag.putString("group", this.group);
        }
        ListTag lineList = new ListTag();
        for (String line : this.lines) {
            lineList.add(StringTag.valueOf(line));
        }
        tag.put("lines", lineList);
        tag.putLong("updatedAt", this.updatedAt);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.hasUUID("exporter_id")) {
            this.id = tag.getUUID("exporter_id");
        }
        if (tag.contains("label", Tag.TAG_STRING)) this.label = tag.getString("label");
        if (tag.contains("group", Tag.TAG_STRING)) {
            this.group = tag.getString("group");
        } else {
            this.group = null;
        }
        this.lines = new ArrayList<>();
        if (tag.contains("lines", Tag.TAG_LIST)) {
            ListTag lineList = tag.getList("lines", Tag.TAG_STRING);
            for (int i = 0; i < lineList.size(); i++) {
                this.lines.add(lineList.getString(i));
            }
        }
        this.updatedAt = tag.getLong("updatedAt");
    }

    @Override
    public void onLoad() {
        getOrCreateId();
    }

    public void updateLines(int startRow, List<String> newLines) {
        for (int i = 0; i < newLines.size(); i++) {
            int row = startRow + i;
            if (row >= ConsoleDisplayTarget.MAX_ROWS) break;
            while (this.lines.size() <= row) {
                this.lines.add("");
            }
            this.lines.set(row, newLines.get(i));

        }
        this.updatedAt = System.currentTimeMillis();
        setChanged();
    }

    private UUID getOrCreateId() {
        if (this.id == null && (level != null && !level.isClientSide)) {
            this.id = UUID.randomUUID();
            setChanged();
        }
        return this.id;
    }

    public ExporterSnapshot toSnapshot() {
        return new ExporterSnapshot(getOrCreateId().toString(), this.label, this.group, new Position(this.level.dimension().location().toString(), this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()), List.copyOf(this.lines), this.updatedAt);
    }
}
