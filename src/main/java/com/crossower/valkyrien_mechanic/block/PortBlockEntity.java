package com.crossower.valkyrien_mechanic.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class PortBlockEntity extends BlockEntity implements ConnectionSystem.ConnectableBlockEntity
{
    private final ConnectionSystem.PortLinks links = new ConnectionSystem.PortLinks();
    private UUID uid = UUID.randomUUID();
    private final Map<Integer, Float> lastInputs = new HashMap<>();

    protected PortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState)
    {
        super(type, pos, blockState);
    }


    @Override
    public List<ConnectionSystem.Port> getPorts()
    {
        return List.of();
    }

    @Override
    public ConnectionSystem.PortLinks getLinks()
    {
        return links;
    }

    @Override
    public void onLinksChanged()
    {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        links.save(tag);
        tag.putUUID("uid", uid);
        tag.putIntArray("lost", lostPorts.stream().mapToInt(Integer::intValue).toArray());
    }

    @Override public void load(CompoundTag tag)
    {
        super.load(tag);
        links.load(tag);
        if (tag.hasUUID("uid")) uid = tag.getUUID("uid");
        for (int p : tag.getIntArray("lost")) lostPorts.add(p);
    }

    @Override
    public UUID getUid() {return uid;}

    @Override public CompoundTag getUpdateTag() { CompoundTag tag = super.getUpdateTag(); links.save(tag); return tag; }

    @Override public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public float getOutput(int portId)
    {
        return 0f;
    }

    protected void onInputChanged(int portId, float value)
    {

    }

    private void validateLinks()
    {
        if (level == null) return;
        boolean changed = false;
        for (Integer key : new ArrayList<>(getLinks().all().keySet()))
        {
            ConnectionSystem.PortLinks.Link link = getLinks().all().get(key);
            BlockPos srcPos = link.resolve(worldPosition);
            if (!level.hasChunkAt(srcPos)) continue;
            boolean valid = level.getBlockEntity(srcPos) instanceof ConnectionSystem.ConnectableBlockEntity src
                    && src.getUid().equals(link.sourceUid());
            int port = ConnectionSystem.PortLinks.portOf(key);
            if (valid)
            {
                lostPorts.remove(port);
            }
            else
            {
                getLinks().remove(key);
                lostPorts.add(port);
                changed = true;
            }
        }
        if (changed)
        {
            for (int port : lostPorts)
            {
                if (!isLinked(port))
                {
                    lastInputs.put(port, 0f);
                    onInputChanged(port, 0f);
                }
            }
            onLinksChanged();
        }
    }

    public void serverTick()
    {
        if (level == null) return;
        validateLinks();
        for (ConnectionSystem.Port port : getPorts())
        {
            if (port.type() == ConnectionSystem.PortType.OUTPUT) continue;
            float value = readInput(port.id());
            if (value != lastInputs.getOrDefault(port.id(), 0f)) {
                lastInputs.put(port.id(), value);
                onInputChanged(port.id(), value);
            }
        }
    }

    private float readInput(int portId) {
        ConnectionSystem.PortLinks.Link link = getLinks().all().get(ConnectionSystem.PortLinks.slotKey(portId, 0));
        if (link == null) return 0f;
        BlockPos srcPos = link.resolve(worldPosition);
        if (!level.hasChunkAt(srcPos)) return lastInputs.getOrDefault(portId, 0f);
        if (level.getBlockEntity(srcPos) instanceof ConnectionSystem.ConnectableBlockEntity src) {
            return src.getOutput(link.sourcePort());
        }
        return 0f;
    }

    public static <T extends BlockEntity>BlockEntityTicker<T> serverTicker(Level level) {
        if (level.isClientSide) return null;
        return (l, pos, state, be) -> {
            if (be instanceof PortBlockEntity p) {
                p.serverTick();
            }
        };
    }

    @Override
    public void onPortUse(int portId, ServerPlayer player)
    {
        if (getLinks().all().keySet().removeIf(k -> ConnectionSystem.PortLinks.portOf(k) == portId))
            onLinksChanged();
    }

    @Nullable
    protected ConnectionSystem.ConnectableBlockEntity getSource(int inputPortID)
    {
        ConnectionSystem.PortLinks.Link link = getLinks().all().get(ConnectionSystem.PortLinks.slotKey(inputPortID, 0));
        if (link == null || level == null) return null;
        BlockPos srcPos = link.resolve(worldPosition);
        if (!level.hasChunkAt(srcPos)) return null;
        return level.getBlockEntity(srcPos) instanceof  ConnectionSystem.ConnectableBlockEntity con ? con : null;
    }

    protected boolean isLinked(int portId)
    {
        for (Integer key : getLinks().all().keySet())
            if (ConnectionSystem.PortLinks.portOf(key) == portId) return true;
        return false;
    }

    protected boolean isSignalControlled(int portId)
    {
        return isLinked(portId) || lostPorts.contains(portId);
    }

    protected List<Float> readInputs(int portId)
    {
        List<Float> values = new ArrayList<>();
        if (level == null) return values;
        for (Map.Entry<Integer, ConnectionSystem.PortLinks.Link> e : getLinks().all().entrySet())
        {
            if (ConnectionSystem.PortLinks.portOf(e.getKey()) != portId) continue;
            BlockPos srcPos = e.getValue().resolve(worldPosition);
            if (!level.hasChunkAt(srcPos)) continue;
            if (level.getBlockEntity(srcPos) instanceof ConnectionSystem.ConnectableBlockEntity src)
                values.add(src.getOutput(e.getValue().sourcePort()));
        }
        return values;
    }

    private final Set<Integer> lostPorts = new HashSet<>();

}
