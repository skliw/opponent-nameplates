package com.opponentnameplates;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;

/**
 * Reads the game's boss health bar, which gives the boss's exact hitpoints. Never changes it. Client thread only.
 */
@Singleton
class BossBar
{
	private final Client client;

	private int cachedNameId = -1;
	private String cachedName = "";

	@Inject
	BossBar(Client client)
	{
		this.client = client;
	}

	/**
	 * @return true while the game is showing its boss bar with hitpoints, for an NPC
	 */
	boolean isShowing()
	{
		Widget hp = client.getWidget(InterfaceID.HpbarHud.HP);
		return hp != null && !hp.isHidden() && getNpcId() > 0 && getMaxHp() > 0;
	}

	int getNpcId()
	{
		return client.getVarpValue(VarPlayerID.HPBAR_HUD_NPC);
	}

	int getCurrentHp()
	{
		return client.getVarbitValue(VarbitID.HPBAR_HUD_HP);
	}

	int getMaxHp()
	{
		return client.getVarbitValue(VarbitID.HPBAR_HUD_BASEHP);
	}

	/**
	 * @return true if this NPC is the one on the game's boss bar. Matches by name as well as ID, because some bosses
	 * (such as Tekton) change ID with each phase while the boss bar keeps an older one.
	 */
	boolean isBoss(NPC npc)
	{
		if (!isShowing())
		{
			return false;
		}
		int id = getNpcId();
		if (npc.getId() == id)
		{
			return true;
		}
		NPCComposition composition = npc.getComposition();
		if (composition != null && composition.getId() == id)
		{
			return true;
		}
		String bossName = getBossName(id);
		return !bossName.isEmpty() && bossName.equalsIgnoreCase(Names.of(npc));
	}

	private String getBossName(int id)
	{
		if (id != cachedNameId)
		{
			cachedNameId = id;
			NPCComposition composition = client.getNpcDefinition(id);
			cachedName = composition != null ? Names.of(composition) : "";
		}
		return cachedName;
	}
}
