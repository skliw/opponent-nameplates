package com.opponentnameplates;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.NPCManager;

/**
 * An NPC's max hitpoints, from RuneLite's NPC data. That data has one number per NPC, which is right almost
 * everywhere, but not in raids, where NPC HP scales with the party. NPCs that scale by published formulas are
 * worked out by {@link ScaledXpBonus}; any other raid NPC's max is unknown and its nameplate shows a percentage.
 * Bosses on the game's own boss bar don't come here: it gives their exact HP. Client thread only.
 */
@Singleton
class NpcHitpoints
{
	// TOB_CLIENT_PARTYSTATUS / TOA_CLIENT_PARTYSTATUS once the player is inside the raid
	private static final int PARTY_INSIDE = 2;

	private final Client client;
	private final NPCManager npcManager;
	private final ScaledXpBonus scaledXpBonus;

	@Inject
	NpcHitpoints(Client client, NPCManager npcManager, ScaledXpBonus scaledXpBonus)
	{
		this.scaledXpBonus = scaledXpBonus;
		this.client = client;
		this.npcManager = npcManager;
	}

	/**
	 * @return the NPC's max hitpoints, or null if they aren't known
	 */
	Integer maxHp(NPC npc)
	{
		if (ScaledXpBonus.knowsMaxHp(npc.getId()))
		{
			// Tombs of Amascut and Fractured Archive NPCs that scale by published formulas
			return scaledXpBonus.maxHp(npc);
		}
		Integer base = npcManager.getHealth(npc.getId());
		if (base == null || base <= 0 || inScalingRaid())
		{
			return null;
		}
		return base;
	}

	/**
	 * @return true inside the Chambers of Xeric, the Theatre of Blood or the Tombs of Amascut, where NPC HP scales
	 */
	private boolean inScalingRaid()
	{
		return client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1
			|| client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS) >= PARTY_INSIDE
			|| client.getVarbitValue(VarbitID.TOA_CLIENT_PARTYSTATUS) >= PARTY_INSIDE;
	}
}
