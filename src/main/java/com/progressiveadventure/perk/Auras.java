package com.progressiveadventure.perk;

import com.progressiveadventure.ProgressiveAdventure;
import com.progressiveadventure.config.PamConfig;
import com.progressiveadventure.mixin.LivingEntityAccessor;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Aura perks: they work on the owner and on players and pets nearby. Each aura is a status effect (amplifier = tier - 1),
 * so everyone sees its icon, like a beacon's. It is renewed while you're in range and runs out a few seconds after.
 * Auras of one kind don't add up: the strongest counts.
 */
public final class Auras {
	private static final Identifier TAILWIND_MODIFIER = ProgressiveAdventure.id("tailwind");
	/** The effect is renewed when less than this is left. Longer than the second between two ticks, so it never drops out. */
	private static final int RENEW_BELOW_TICKS = 40;
	private static final int DURATION_TICKS = 80;

	public static final Holder<MobEffect> TAILWIND = register("tailwind", new TailwindEffect());
	public static final Holder<MobEffect> GUARDIAN = register("guardian", new AuraEffect(0xE8B84A));
	public static final Holder<MobEffect> WARM_HEARTH = register("warm_hearth", new AuraEffect(0xFF7A3C));

	private Auras() {
	}

	/** Registers the effects (loads this class). */
	public static void init() {
	}

	private static Holder<MobEffect> register(String id, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ProgressiveAdventure.id(id), effect);
	}

	/** Called once per second. */
	public static void tick(MinecraftServer server) {
		// Everyone is healed once, also when several Warm Hearths reach them
		Set<LivingEntity> warmed = new HashSet<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			int tailwind = Perks.tier(player, Perks.TAILWIND_1, Perks.TAILWIND_2, Perks.TAILWIND_3);
			int guardian = Perks.tier(player, Perks.GUARDIAN_1, Perks.GUARDIAN_2, Perks.GUARDIAN_3);
			int warmHearth = Perks.tier(player, Perks.WARM_HEARTH_1, Perks.WARM_HEARTH_2, Perks.WARM_HEARTH_3);
			if (tailwind + guardian + warmHearth == 0 || !player.isAlive() || player.isSpectator()) {
				continue;
			}
			double radius = PamConfig.get().auraRadius;
			List<LivingEntity> nearby = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
					entity -> entity.distanceToSqr(player) <= radius * radius && reaches(player, entity));
			for (LivingEntity entity : nearby) {
				give(entity, TAILWIND, tailwind);
				give(entity, GUARDIAN, guardian);
				give(entity, WARM_HEARTH, warmHearth);
				if (warmHearth > 0) {
					warmed.add(entity);
				}
			}
		}
		warmed.forEach(Auras::warm);
	}

	/** Players and tamed animals (anyone's), but not those of another team. */
	private static boolean reaches(ServerPlayer player, LivingEntity entity) {
		if (!entity.isAlive() || entity.isSpectator()
				|| !(entity instanceof Player || (entity instanceof OwnableEntity pet && pet.getOwnerReference() != null))) {
			return false;
		}
		return player.getTeam() == null || entity.getTeam() == null || player.isAlliedTo(entity);
	}

	private static void give(LivingEntity entity, Holder<MobEffect> effect, int tier) {
		if (tier == 0) {
			return;
		}
		MobEffectInstance current = entity.getEffect(effect);
		if (current != null && (current.getAmplifier() > tier - 1
				|| (current.getAmplifier() == tier - 1 && !current.endsWithin(RENEW_BELOW_TICKS)))) {
			return;
		}
		// Ambient and without particles: an aura is always on, so only the icon shows
		entity.addEffect(new MobEffectInstance(effect, DURATION_TICKS, tier - 1, true, false, true));
	}

	private static void warm(LivingEntity entity) {
		MobEffectInstance effect = entity.getEffect(WARM_HEARTH);
		if (effect == null || entity.getHealth() >= entity.getMaxHealth()) {
			return;
		}
		PamConfig config = PamConfig.get();
		long second = entity.level().getGameTime() / 20;
		List<Integer> seconds = config.warmHearthHealSeconds;
		int interval = Math.max(1, seconds.get(Math.min(effect.getAmplifier(), seconds.size() - 1)));
		long sinceDamage = entity.level().getGameTime() - ((LivingEntityAccessor) entity).pam$lastDamageStamp();
		if (second % interval == 0 && sinceDamage >= config.warmHearthQuietSeconds * 20L) {
			entity.heal(1f);
		}
	}

	/** Guardian: multiplier for damage this player or pet takes, for anything a mob does (hits, arrows, explosions). */
	public static float damageTakenMultiplier(LivingEntity entity, DamageSource source) {
		MobEffectInstance effect = source.getEntity() instanceof Mob ? entity.getEffect(GUARDIAN) : null;
		return effect == null ? 1f : (float) (1 - PamConfig.listValue(PamConfig.get().guardianDamageReductions, effect.getAmplifier()));
	}

	private static class AuraEffect extends MobEffect {
		AuraEffect(int color) {
			super(MobEffectCategory.BENEFICIAL, color);
		}
	}

	/** Vanilla's effect modifiers grow by the same step per level; this one reads the bonus per tier from the config. */
	private static class TailwindEffect extends AuraEffect {
		TailwindEffect() {
			super(0xBFEFFF);
		}

		@Override
		public void addAttributeModifiers(AttributeMap attributes, int amplifier) {
			AttributeInstance speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
			if (speed != null) {
				speed.addOrUpdateTransientModifier(new AttributeModifier(TAILWIND_MODIFIER,
						PamConfig.listValue(PamConfig.get().tailwindSpeedBonuses, amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
			}
		}

		@Override
		public void removeAttributeModifiers(AttributeMap attributes) {
			AttributeInstance speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
			if (speed != null) {
				speed.removeModifier(TAILWIND_MODIFIER);
			}
		}
	}
}
