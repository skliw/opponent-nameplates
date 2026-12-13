package com.opponentnameplates;

import com.google.common.base.Strings;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ParamID;
import net.runelite.api.Player;
import net.runelite.client.util.Text;

/**
 * The names shown on nameplates.
 */
final class Names
{
	private Names()
	{
	}

	static String of(Player player)
	{
		// The game puts non-breaking spaces in some names
		return Text.removeTags(Strings.nullToEmpty(player.getName())).replace(' ', ' ');
	}

	static String of(NPC npc)
	{
		NPCComposition composition = npc.getTransformedComposition();
		if (composition != null)
		{
			return of(composition);
		}
		return Text.removeTags(Strings.nullToEmpty(npc.getName()));
	}

	/**
	 * Some NPCs have a longer name for health bars, such as raid bosses.
	 */
	static String of(NPCComposition composition)
	{
		String longName = composition.getStringValue(ParamID.NPC_HP_NAME);
		if (!Strings.isNullOrEmpty(longName))
		{
			return longName;
		}
		return Text.removeTags(Strings.nullToEmpty(composition.getName()));
	}
}
