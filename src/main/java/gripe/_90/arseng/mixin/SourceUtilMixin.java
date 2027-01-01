package gripe._90.arseng.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.hollingsworth.arsnouveau.api.source.ISpecialSourceProvider;
import com.hollingsworth.arsnouveau.api.source.SourceProvider;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import gripe._90.arseng.block.entity.MESourceJarBlockEntity;

@Mixin(value = SourceUtil.class, remap = false)
public abstract class SourceUtilMixin {
    // spotless:off
    @WrapOperation(
            method = "canGiveSource",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    // spotless:on
    private static BlockEntity addMESourceJarToGive(
            Level level, BlockPos pos, Operation<BlockEntity> original, @Local List<ISpecialSourceProvider> posList) {
        var be = original.call(level, pos);

        if (be instanceof MESourceJarBlockEntity jar && jar.canAcceptSource()) {
            arseng$addUniqueJar(posList, jar, pos);
        }

        return be;
    }

    // spotless:off
    @WrapOperation(
            method = "canTakeSource",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    // spotless:on
    private static BlockEntity addMESourceJarToTake(
            Level level, BlockPos pos, Operation<BlockEntity> original, @Local List<ISpecialSourceProvider> posList) {
        var be = original.call(level, pos);

        if (be instanceof MESourceJarBlockEntity jar && jar.canProvideSource()) {
            arseng$addUniqueJar(posList, jar, pos);
        }

        return be;
    }

    @Unique
    private static void arseng$addUniqueJar(
            List<ISpecialSourceProvider> posList, MESourceJarBlockEntity jar, BlockPos pos) {
        var grid = jar.getMainNode().getGrid();

        if (grid == null) {
            return;
        }

        for (var provider : posList) {
            if (provider.getSource() instanceof MESourceJarBlockEntity other
                    && other.getMainNode().getGrid() == grid) {
                return;
            }
        }

        posList.add(new SourceProvider(jar, pos.immutable()));
    }
}
