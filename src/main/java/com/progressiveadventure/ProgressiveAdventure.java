package com.progressiveadventure;

import com.progressiveadventure.bestiary.Bestiary;
import com.progressiveadventure.bestiary.BestiaryInfo;
import com.progressiveadventure.challenge.Challenges;
import com.progressiveadventure.command.PamCommand;
import com.progressiveadventure.config.PamConfig;
import com.progressiveadventure.data.PamAttachments;
import com.progressiveadventure.journal.JournalContent;
import com.progressiveadventure.journal.Journals;
import com.progressiveadventure.milestone.Progression;
import com.progressiveadventure.milestone.Trackers;
import com.progressiveadventure.network.PamNetworking;
import com.progressiveadventure.perk.Auras;
import com.progressiveadventure.perk.Cooldown;
import com.progressiveadventure.perk.DeathPerks;
import com.progressiveadventure.perk.MovementPerks;
import com.progressiveadventure.perk.PerkEffects;
import com.progressiveadventure.skill.Archery;
import com.progressiveadventure.skill.Farming;
import com.progressiveadventure.skill.Melee;
import com.progressiveadventure.skill.MeleeMoves;
import com.progressiveadventure.skill.PlacedBlocks;
import com.progressiveadventure.skill.Skills;
import com.progressiveadventure.waypoint.WaypointContent;
import com.progressiveadventure.waypoint.Waypoints;
import com.progressiveadventure.world.Elites;
import com.progressiveadventure.world.MobUnlocks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProgressiveAdventure implements ModInitializer {
	public static final String MOD_ID = "progressive_adventure";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PamConfig.load();
		WaypointContent.init();
		JournalContent.init();
		Auras.init();
		PamAttachments.init();
		PamNetworking.init();
		Challenges.init();

		// After all mods registered their mobs, so modded ids in the config are known
		ServerLifecycleEvents.SERVER_STARTED.register(server -> MobUnlocks.loadConfig());
		// In singleplayer the JVM (and these static maps) outlive the world, and the next world has the same player UUID
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			PamAttachments.onServerStopped();
			Trackers.onServerStopped();
			PerkEffects.onServerStopped();
			Melee.onServerStopped();
			MeleeMoves.onServerStopped();
			Cooldown.onServerStopped();
			DeathPerks.onServerStopped();
			MovementPerks.onServerStopped();
			Waypoints.onServerStopped();
			Journals.onServerStopped();
			Challenges.onServerStopped();
			MobUnlocks.onServerStopped();
			BestiaryInfo.clearCache();
		});
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> BestiaryInfo.clearCache());
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			Trackers.onDisconnect(handler.player);
			Cooldown.onDisconnect(handler.player);
			Journals.onDisconnect(handler.player);
			Challenges.onDisconnect(handler.player);
		});
		ServerPlayerEvents.JOIN.register(player -> {
			Progression.apply(player);
			Bestiary.checkCollections(player, PamAttachments.progress(player));
			Skills.checkAdvancements(player, PamAttachments.progress(player));
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			Progression.apply(newPlayer);
			if (!alive) {
				DeathPerks.onRespawn(newPlayer);
			}
		});

		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			Challenges.beforeDeath(entity, source);
			return true;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player) {
				Trackers.onDeath(player);
				Challenges.onPlayerHurt(player, source);
			} else if (source.getEntity() instanceof ServerPlayer player) {
				Challenges.onKill(player, entity, source);
				Bestiary.onKill(player, entity, source);
				PerkEffects.onKill(player, entity);
				Archery.onKill(entity, source);
				Melee.onKill(entity, source);
			}
			Elites.onDeath(entity, source);
			Challenges.onDeath(entity);
		});

		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof ServerPlayer player) {
				PerkEffects.onDamaged(player);
				if (damageTaken > 0) {
					Waypoints.onDamaged(player);
					Challenges.onPlayerHurt(player, source);
				}
			}
			if (source.getEntity() instanceof ServerPlayer attacker && attacker != entity) {
				Challenges.onAttack(attacker, entity);
			}
			Elites.onDamage(entity, source, damageTaken);
			Archery.onDamage(entity, source, damageTaken, blocked);
			Melee.onDamage(entity, source, damageTaken, blocked);
		});
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			Elites.onLoad(entity);
			Waypoints.onEntityLoad(entity, level);
		});

		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> Waypoints.canBreak(player, level, pos, state));

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer serverPlayer)) {
				return;
			}
			boolean placed = PlacedBlocks.remove(level, pos);
			if (!placed) {
				Skills.onBlockBroken(serverPlayer, state);
				PerkEffects.onNaturalBlockBroken(serverPlayer, (ServerLevel) level, pos, state, blockEntity);
			}
			// Grown crops count even when planted by a player; Farming checks placement itself
			Farming.onBlockBroken(serverPlayer, (ServerLevel) level, pos, state, blockEntity, placed);
		});

		UseBlockCallback.EVENT.register(Farming::onUseBlock);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				Trackers.tick(server);
				MobUnlocks.tick(server);
				DeathPerks.tick(server);
				Auras.tick(server);
			}
			MovementPerks.tick(server);
			PerkEffects.tick();
			Melee.tick();
			MeleeMoves.tick(server);
			Waypoints.tick(server);
			Journals.tick(server);
			Challenges.tick(server);
			// Last, so changes from the handlers above go out in the same packet
			PamAttachments.flushAllProgress();
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> PamCommand.register(dispatcher));

		LOGGER.info("PAM: Progressive Adventure Mod loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
