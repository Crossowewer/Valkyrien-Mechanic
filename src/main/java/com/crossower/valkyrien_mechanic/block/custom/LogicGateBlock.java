package com.crossower.valkyrien_mechanic.block.custom;

import com.crossower.valkyrien_mechanic.block.PortBlockEntity;
import com.crossower.valkyrien_mechanic.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LogicGateBlock extends Block implements EntityBlock
{
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty LOGIC_TYPE = IntegerProperty.create("logic_type", 0, 5);
    // AND, OR, XOR, NAND, NOR, XNOR
    public static final DirectionProperty FACING =  BlockStateProperties.FACING;


    public LogicGateBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(this.stateDefinition.any()
            .setValue(POWERED, false)
            .setValue(FACING, Direction.NORTH)
            .setValue(LOGIC_TYPE, 0));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, @NotNull BlockState state)
    {
        return ModBlockEntities.LOGIC_GATE_BLOCK_ENTITY.get().create(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(POWERED);
        builder.add(FACING);
        builder.add(LOGIC_TYPE);
    }
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide)
        {
            int changedType;

            if (player.isSecondaryUseActive()) {
                changedType = state.getValue(LOGIC_TYPE) - 1;
            }
            else changedType = state.getValue(LOGIC_TYPE) + 1;

            if (changedType > 5) {
                changedType = 0;
            }
            else if (changedType < 0) changedType = 5;
            level.setBlock(pos, state.setValue(LOGIC_TYPE, changedType), 11);
            String gate_name;
            switch (changedType) {
                case 0: gate_name = "AND"; break;
                case 1: gate_name = "OR"; break;
                case 2: gate_name = "XOR"; break;
                case 3: gate_name = "NAND"; break;
                case 4: gate_name = "NOR"; break;
                case 5: gate_name = "XNOR"; break;
                default: gate_name = "bwaaa you broke something"; break;
            }
            player.displayClientMessage(Component.literal("Logic gate mode : " + gate_name), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getNearestLookingDirection();

        Player player = context.getPlayer();

        if (player != null && player.isSecondaryUseActive()) {
            facing = facing.getOpposite();
        }

        if (facing == Direction.DOWN || facing == Direction.UP) {
            facing = facing.getOpposite();
        }

        return defaultBlockState().setValue(FACING, facing);
    }
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return PortBlockEntity.serverTicker(level);
    }
}
