package com.opponentnameplates;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.client.util.Text;

/**
 * Keeps the set of NPCs the player is fighting, fed by the plugin's event handlers. Players are never tracked.
 * Client thread only.
 */
@Singleton
class FightTracker
{
	private static final int NO_ANIMATION = -1;

	/**
	 * One NPC the player is fighting, or that is coming for the player.
	 */
	static final class Fight
	{
		private int lastEngagedTick;
		/** An attack has happened between the player and this NPC, either way. */
		private boolean attacked;
		/** The player has landed a hitsplat on it. */
		private boolean hitByMe;

		boolean isAttacked()
		{
			return attacked;
		}

		boolean isHitByMe()
		{
			return hitByMe;
		}
	}

	private final Client client;
	private final BossBar bossBar;
	private final Map<NPC, Fight> fights = new HashMap<>();
	private int tickCount;

	@Inject
	FightTracker(Client client, BossBar bossBar)
	{
		this.client = client;
		this.bossBar = bossBar;
	}

	Fight get(NPC npc)
	{
		return npc == null ? null : fights.get(npc);
	}

	void clear()
	{
		fights.clear();
	}

	/**
	 * The player started interacting with something, or something started interacting with the player. This only
	 * tracks the NPC; "Fighting me" waits for an attack.
	 */
	void onInteractingChanged(Actor source, Actor target)
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return;
		}
		if (source == local)
		{
			// Interacting also covers talking and following, so only attackable NPCs are tracked
			if (target instanceof NPC && isAttackable((NPC) target))
			{
				Fight fight = track((NPC) target);
				if (local.getAnimation() != NO_ANIMATION)
				{
					// Already adjacent and swinging
					fight.attacked = true;
				}
			}
			return;
		}
		// Something is coming for the player. Bosses are never tracked this way: in group content that would show
		// who the boss is focusing, which the plugin hub does not allow.
		if (target == local && source instanceof NPC && isAttackable((NPC) source) && !isBoss((NPC) source))
		{
			track((NPC) source);
		}
	}

	/**
	 * An actor started an animation. An animation while targeting an NPC is an attack, which covers melee, ranged and
	 * magic alike, before any projectile lands.
	 */
	void onAnimationChanged(Actor actor)
	{
		Player local = client.getLocalPlayer();
		if (local == null || actor == null || actor.getAnimation() == NO_ANIMATION)
		{
			return;
		}
		if (actor == local)
		{
			Actor target = local.getInteracting();
			Fight fight = target instanceof NPC ? fights.get(target) : null;
			if (fight != null)
			{
				fight.attacked = true;
				fight.lastEngagedTick = tickCount;
			}
			return;
		}
		// A tracked NPC attacking the player. Bosses were never tracked as attackers, so this can't reveal focus.
		Fight fight = actor instanceof NPC ? fights.get(actor) : null;
		if (fight != null && actor.getInteracting() == local && !isBoss((NPC) actor))
		{
			fight.attacked = true;
		}
	}

	void onHitsplat(Actor actor, boolean mine)
	{
		if (mine && actor instanceof NPC && isAttackable((NPC) actor))
		{
			Fight fight = track((NPC) actor);
			fight.hitByMe = true;
			fight.attacked = true;
		}
	}

	/**
	 * @param keepTicks how long an NPC counts as fought after the fight stops
	 */
	void onGameTick(int keepTicks)
	{
		tickCount++;
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return;
		}
		Actor target = local.getInteracting();
		for (Iterator<Map.Entry<NPC, Fight>> it = fights.entrySet().iterator(); it.hasNext(); )
		{
			Map.Entry<NPC, Fight> entry = it.next();
			NPC npc = entry.getKey();
			Fight fight = entry.getValue();
			if (target == npc)
			{
				fight.lastEngagedTick = tickCount;
				if (local.getAnimation() != NO_ANIMATION)
				{
					fight.attacked = true;
				}
			}
			else if (npc.getInteracting() == local && !isBoss(npc))
			{
				// Being attacked by a boss never keeps it fought: how long its nameplate stayed would show who the boss
				// is focusing
				fight.lastEngagedTick = tickCount;
			}
			else if (tickCount - fight.lastEngagedTick > keepTicks)
			{
				it.remove();
			}
		}
	}

	void onDespawn(NPC npc)
	{
		fights.remove(npc);
	}

	boolean isCurrentTarget(NPC npc)
	{
		Player local = client.getLocalPlayer();
		return local != null && local.getInteracting() == npc;
	}

	private Fight track(NPC npc)
	{
		Fight fight = fights.computeIfAbsent(npc, n -> new Fight());
		fight.lastEngagedTick = tickCount;
		return fight;
	}

	boolean isBoss(NPC npc)
	{
		return bossBar.isBoss(npc) || KnownBosses.isBoss(npc);
	}

	/**
	 * @return true where the game offers "Attack" on players: the Wilderness, PvP worlds, LMS and so on
	 */
	boolean canAttackPlayers()
	{
		String[] options = client.getPlayerOptions();
		if (options == null)
		{
			return false;
		}
		for (String option : options)
		{
			if (option != null && "Attack".equalsIgnoreCase(Text.removeTags(option)))
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Filters out followers like pets, which interact with the player but cannot be fought.
	 */
	static boolean isAttackable(NPC npc)
	{
		NPCComposition composition = npc.getTransformedComposition();
		if (composition == null)
		{
			return false;
		}
		for (String action : composition.getActions())
		{
			if ("Attack".equals(action))
			{
				return true;
			}
		}
		return false;
	}
}
