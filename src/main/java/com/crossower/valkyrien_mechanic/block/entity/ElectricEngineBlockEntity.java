package com.crossower.valkyrien_mechanic.block.entity;

import com.crossower.valkyrien_mechanic.block.ConnectionSystem;
import com.crossower.valkyrien_mechanic.block.PortBlockEntity;
import com.crossower.valkyrien_mechanic.block.custom.ElectricEngineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Set;

public class ElectricEngineBlockEntity extends PortBlockEntity implements ConnectionSystem.RotationSource
{
    public static final int GEARS =  12;
    private static final float TORQUE = 70000f;
    private static final float[] RPM = {0f, 5f, 10f, 15f, 25f, 40f, 65f, 105f, 170f, 275f, 445f, 720f, 1165f};

    @Override
    public List<ConnectionSystem.Port> getPorts()
    {
        return List.of(ConnectionSystem.Port.both(0, ConnectionSystem.SignalType.MOTOR,
                Set.of(ConnectionSystem.SignalType.LOGIC,
                        ConnectionSystem.SignalType.CONTROL_SEAT),
                0xFFfcc71a,
                0.5f, 0.5f, 0.5f));
    }

    @Override
    public void serverTick()
    {
        super.serverTick();
        if (level == null || level.isClientSide) return;
        int gear = Math.min(getBlockState().getValue(ElectricEngineBlock.GEAR), GEARS);
        boolean active = !isSignalControlled(0) || Math.abs(input) > 0.5f;
        int target = active ? gear : 0;

        BlockState s = getBlockState();
        if(s.getValue(ElectricEngineBlock.POWER) != target) {
            level.setBlock(worldPosition, s.setValue(ElectricEngineBlock.POWER, target), Block.UPDATE_ALL);
        }
    }

    @Override
    public float getTorque()
    {
        return getBlockState().getValue(ElectricEngineBlock.POWER) > 0 ? TORQUE : 0f;
    }
    @Override
    public float getMaxSpeed()
    {
        return RPM[Math.min(getBlockState().getValue(ElectricEngineBlock.POWER), GEARS)];
    }
    @Override
    public int getDirection()
    {
        return getBlockState().getValue(ElectricEngineBlock.POWER) > 0 ? (input < -0.5f ? -1 : 1) : 0;
    }
    @Override
    public float getTargetAngle()
    {
        return Float.NaN;
    }

    private float input = 0f;
    @Override
    protected void onInputChanged(int portId, float value)
    {
        if (portId == 0) input = value;
    }

    @Override
    public float getOutput(int portId)
    {
        return getBlockState().getValue(ElectricEngineBlock.GEAR) > 0 ? 1f : 0f;
    }

    protected ElectricEngineBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(ModBlockEntities.ELECTRIC_ENGINE_BLOCK_ENTITY.get(), pos, blockState);
    }
}
