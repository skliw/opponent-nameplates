package com.opponentnameplates;

import java.util.Collections;
import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * Everything needed to draw one nameplate, rebuilt every frame.
 */
@Value
@Builder(toBuilder = true)
class BarData
{
	/** The NPC's ID, for NPC lists and breakpoints; 0 for players. */
	int npcId;
	String name;
	int combatLevel;
	int currentHp;
	int maxHp;
	/** False when only a percentage is known. */
	boolean hitpointsKnown;
	/** The player has hit this NPC. */
	boolean engaged;
	/** Damage the player has dealt that hasn't landed yet. */
	int queuedDamage;
	/** Party members' damage that hasn't landed yet, one part per member. */
	@Builder.Default
	List<QueuedPart> partyQueued = Collections.emptyList();

	/**
	 * One party member's queued damage. The slot picks their colour.
	 */
	@Value
	static class QueuedPart
	{
		int damage;
		int slot;
	}

	double fraction()
	{
		return maxHp > 0 ? Math.max(0, Math.min(1, currentHp / (double) maxHp)) : 0;
	}
}
