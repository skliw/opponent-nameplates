package com.opponentnameplates;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * What a nameplate does when its NPC dies.
 */
@Getter
@RequiredArgsConstructor
public enum DeathMode
{
	FADE("Fade out"),
	HIDE("Hide at once"),
	KEEP("Keep at 0%");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
