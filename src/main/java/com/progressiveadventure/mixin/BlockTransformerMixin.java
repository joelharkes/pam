package com.progressiveadventure.mixin;

import com.progressiveadventure.perk.PerkEffects;
import com.progressiveadventure.perk.Perks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Block transformers do what shovels, axes and hoes do to a block since Minecraft 26.3. */
@Mixin(BlockTransformer.class)
public class BlockTransformerMixin {
	/**
	 * Path Maker: making a path also flattens the 8 blocks around it (sneak for a single block). Each extra block
	 * uses durability like the first one (Sturdy Shovel applies), and it stops when the shovel breaks.
	 */
	@Inject(method = "transformBlock", at = @At("RETURN"))
	private void pam$pathMaker(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		BlockPos center = context.getClickedPos();
		if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown()
				|| cir.getReturnValue() != InteractionResult.SUCCESS || !level.getBlockState(center).is(Blocks.DIRT_PATH)
				|| !context.getItemInHand().is(ItemTags.SHOVELS) || !Perks.has(player, Perks.PATH_MAKER)) {
			return;
		}
		ItemStack shovel = context.getItemInHand();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
			if (shovel.isEmpty()) {
				return; // shovel broke
			}
			if (level.getBlockState(pos).is(BlockTags.TURNS_INTO_DIRT_PATH) && level.getBlockState(pos.above()).isAir() && PerkEffects.mayChangeBlock(player, level, pos)) {
				level.setBlock(pos, Blocks.DIRT_PATH.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
				shovel.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
			}
		}
	}
}
