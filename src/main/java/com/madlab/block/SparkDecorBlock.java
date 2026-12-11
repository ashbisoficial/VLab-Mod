package com.madlab.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Decoración de cable roto: suelta chispas y humo de vez en cuando (solo efecto visual y sonido). */
public class SparkDecorBlock extends DecorBlock {
    private final double sparkY;

    public SparkDecorBlock(Properties properties, double[][] boxes, double sparkY) {
        super(properties, boxes);
        this.sparkY = sparkY;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            int n = 1 + random.nextInt(3);
            for (int i = 0; i < n; i++) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + sparkY,
                        pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                        (random.nextDouble() - 0.5) * 0.12, random.nextDouble() * 0.05, (random.nextDouble() - 0.5) * 0.12);
            }
        }
        if (random.nextInt(14) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + sparkY + 0.1, pos.getZ() + 0.5, 0, 0.03, 0);
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + sparkY, pos.getZ() + 0.5,
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.04F, 1.8F + random.nextFloat() * 0.4F, false);
        }
    }
}
