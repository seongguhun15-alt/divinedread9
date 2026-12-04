package com.divinedread.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** След ноги. LEFT чередуется, чтобы цепочка выглядела как шаги. */
public class FootprintBlock extends DecalBlock {
    public static final BooleanProperty LEFT = BooleanProperty.create("left");

    public FootprintBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LEFT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LEFT);
    }
}
