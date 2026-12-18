package com.opponentnameplates;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.gameval.NpcID;
import org.junit.Test;

public class RaidBossesTest
{
	private final Map<String, Object> playerState = new HashMap<>();
	private final Player player = fake(Player.class, playerState);
	private final Map<String, Object> clientState = new HashMap<>();
	private final Client client = fake(Client.class, clientState);
	private final FightTracker tracker = new FightTracker(client, new BossBar(client));

	public RaidBossesTest()
	{
		playerState.put("getAnimation", -1);
		playerState.put("getInteracting", null);
		clientState.put("getLocalPlayer", player);
		// The game's boss bar isn't showing
		clientState.put("getWidget", null);
	}

	/**
	 * @return a stand-in whose methods return the given values, by method name
	 */
	private static <T> T fake(Class<T> type, Map<String, Object> values)
	{
		return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) ->
		{
			switch (method.getName())
			{
				case "hashCode":
					return System.identityHashCode(proxy);
				case "equals":
					return proxy == args[0];
				default:
					if (!values.containsKey(method.getName()))
					{
						throw new UnsupportedOperationException(method.getName());
					}
					return values.get(method.getName());
			}
		}));
	}

	private NPC attackerOfPlayer(int id)
	{
		Map<String, Object> composition = new HashMap<>();
		composition.put("getActions", new String[]{null, "Attack"});
		Map<String, Object> npc = new HashMap<>();
		npc.put("getId", id);
		npc.put("getTransformedComposition", fake(NPCComposition.class, composition));
		npc.put("getInteracting", player);
		npc.put("getAnimation", 1);
		return fake(NPC.class, npc);
	}

	@Test
	public void mainBossesOnly()
	{
		assertTrue(RaidBosses.isBoss(NpcID.OLM_HEAD));
		assertTrue(RaidBosses.isBoss(NpcID.TOB_BLOAT_HARD));
		assertFalse(RaidBosses.isBoss(NpcID.RAIDS_SKELETONMYSTIC_A));
		assertFalse(RaidBosses.isBoss(NpcID.TOB_NYLOCAS_FIGHTING_MELEE));
	}

	@Test
	public void raidBossTargetingThePlayerIsNotTracked()
	{
		NPC mystic = attackerOfPlayer(NpcID.RAIDS_SKELETONMYSTIC_A);
		tracker.onInteractingChanged(mystic, player);
		assertNotNull(tracker.get(mystic));

		NPC tekton = attackerOfPlayer(NpcID.RAIDS_TEKTON_FIGHTING_STANDARD);
		tracker.onInteractingChanged(tekton, player);
		tracker.onAnimationChanged(tekton);
		assertNull(tracker.get(tekton));
	}

	@Test
	public void raidBossTargetingThePlayerDoesNotKeepItsNameplate()
	{
		NPC mystic = attackerOfPlayer(NpcID.RAIDS_SKELETONMYSTIC_A);
		NPC tekton = attackerOfPlayer(NpcID.RAIDS_TEKTON_FIGHTING_STANDARD);
		tracker.onHitsplat(mystic, true);
		tracker.onHitsplat(tekton, true);
		for (int i = 0; i < 6; i++)
		{
			tracker.onGameTick(5);
		}
		assertNotNull(tracker.get(mystic));
		assertNull(tracker.get(tekton));
	}
}
