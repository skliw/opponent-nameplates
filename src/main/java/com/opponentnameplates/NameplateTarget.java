package com.opponentnameplates;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Which NPCs get a nameplate, before the allow and deny lists.
 */
@Getter
@RequiredArgsConstructor
public enum NameplateTarget
{
	/** Only the NPC the player is attacking. */
	TARGET("My target"),
	/** NPCs the player has attacked, or that have attacked the player. */
	FIGHTING("Fighting me"),
	/** Also NPCs on their way to attack the player. */
	OPPONENTS("Coming for me"),
	DAMAGED("Been hit"),
	ALL("All");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
