package com.crossower.valkyrien_mechanic.block.entity;

import com.crossower.valkyrien_mechanic.block.ConnectionSystem;
import com.crossower.valkyrien_mechanic.block.PortBlockEntity;
import com.crossower.valkyrien_mechanic.block.custom.LogicGateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Set;

public class LogicGateBlockEntity extends PortBlockEntity
{
    private static final int MAX_INPUTS = 16;

    private static final List<ConnectionSystem.Port> PORTS = List.of(
            ConnectionSystem.Port.both(0, ConnectionSystem.SignalType.LOGIC,
                    Set.of(ConnectionSystem.SignalType.LOGIC), 0xFF1d68bc, 0.5f, 0.5f, 0.5f));

    private volatile float result = 0f;

    public LogicGateBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.LOGIC_GATE_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public List<ConnectionSystem.Port> getPorts() { return PORTS; }

    @Override
    public int maxSources(int portId) { return portId == 0 ? MAX_INPUTS : 1; }

    @Override
    public float getOutput(int portId) { return portId == 0 ? result : 0f; }

    @Override
    public void serverTick()
    {
        super.serverTick();
        if (level == null || level.isClientSide) return;

        int mode = getBlockState().getValue(LogicGateBlock.LOGIC_TYPE);
        float out = evaluate(mode, readInputs(0)) ? 1f : 0f;
        if (out == result) return;
        result = out;

        BlockState s = getBlockState();
        boolean powered = out > 0.5f;
        if (s.getValue(LogicGateBlock.POWERED) != powered)
            level.setBlock(worldPosition, s.setValue(LogicGateBlock.POWERED, powered), Block.UPDATE_CLIENTS);
    }

    private static boolean evaluate(int mode, List<Float> values)
    {
        if (values.isEmpty()) return false;

        int active = 0;
        for (float v : values) if (v > 0.5f) active++;
        int total = values.size();

        return switch (mode)
        {
            case 0 -> active == total;
            case 1 -> active > 0;
            case 2 -> active == 1;
            case 3 -> active < total;
            case 4 -> active == 0;
            default -> active % 2 == 0;
        };
    }
}