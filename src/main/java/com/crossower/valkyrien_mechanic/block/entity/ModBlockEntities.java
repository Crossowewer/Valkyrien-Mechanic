package com.crossower.valkyrien_mechanic.block.entity;

import com.crossower.valkyrien_mechanic.ValkyrienMechanic;
import com.crossower.valkyrien_mechanic.block.ModBlocks;
import com.crossower.valkyrien_mechanic.block.custom.BearingBlock;
import com.crossower.valkyrien_mechanic.block.custom.ElectricEngineBlock;
import com.crossower.valkyrien_mechanic.block.custom.GasEngineBlock;
import com.crossower.valkyrien_mechanic.block.custom.LogicGateBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;


public class ModBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ValkyrienMechanic.MOD_ID);

    public static final RegistryObject<BlockEntityType<ThrusterBlockEntity>> THRUSTER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("thruster_block_entity",
                    () -> BlockEntityType.Builder.of(ThrusterBlockEntity::new, ModBlocks.THRUSTER.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<SwitchBlockEntity>> SWITCH_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("switch_block_entity",
                    () -> BlockEntityType.Builder.of(SwitchBlockEntity::new, ModBlocks.SWITCH.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<LogicButtonBlockEntity>> LOGIC_BUTTON_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("logic_button_block_entity",
                    () -> BlockEntityType.Builder.of(LogicButtonBlockEntity::new, ModBlocks.BUTTON.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<BearingBlockEntity>> BEARING_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("bearing_block_entity",
                    () -> BlockEntityType.Builder.of(BearingBlockEntity::new, ModBlocks.BEARING.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<GasEngineBlockEntity>> GAS_ENGINE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("gas_engine_block_entity",
                    () -> BlockEntityType.Builder.of(GasEngineBlockEntity::new, ModBlocks.GAS_ENGINE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ElectricEngineBlockEntity>> ELECTRIC_ENGINE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("electric_engine_block_entity",
                    () -> BlockEntityType.Builder.of(ElectricEngineBlockEntity::new, ModBlocks.ELECTRIC_ENGINE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<SeatBlockEntity>> SEAT_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("seat_block_entity",
                    () -> BlockEntityType.Builder.of(SeatBlockEntity::new, ModBlocks.SEAT.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<LogicGateBlockEntity>> LOGIC_GATE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("logic_gate_block_entity",
                    () -> BlockEntityType.Builder.of(LogicGateBlockEntity::new, ModBlocks.LOGIC_GATE.get())
                            .build(null));

    public static void register(IEventBus eventBus)
    {
        BLOCK_ENTITIES.register(eventBus);
    }
}
