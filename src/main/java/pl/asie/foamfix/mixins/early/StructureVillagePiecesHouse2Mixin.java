package pl.asie.foamfix.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(StructureVillagePieces.House2.class)
public abstract class StructureVillagePiecesHouse2Mixin {

    @ModifyArg(
        method = "addComponentParts",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/structure/StructureVillagePieces$House2;placeBlockAtCurrentPosition(Lnet/minecraft/world/World;Lnet/minecraft/block/Block;IIIILnet/minecraft/world/gen/structure/StructureBoundingBox;)V",
            ordinal = 8),
        index = 1,
        require = 1)
    private Block foamfix$replaceDoubleSlab(Block block) {
        return block == Blocks.double_stone_slab ? Blocks.anvil : block;
    }
}
