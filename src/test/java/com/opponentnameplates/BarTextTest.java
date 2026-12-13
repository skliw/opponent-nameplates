package com.opponentnameplates;

import static org.junit.Assert.assertEquals;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class BarTextTest
{
	private static final Color QUEUED = Color.ORANGE;

	@Test
	public void percentNeverRoundsALivingNpcToZero()
	{
		assertEquals("0.1%", BarText.percent(1, 5000));
		assertEquals("0.0%", BarText.percent(0, 5000));
		assertEquals("100.0%", BarText.percent(50, 50));
		assertEquals("99.9%", BarText.percent(4999, 5000));
	}

	@Test
	public void unknownMaxFallsBackToPercentage()
	{
		assertEquals("50.0%", BarText.hitpoints(HpDisplay.FLAT, 15, 30, false));
		assertEquals("15 / 30", BarText.hitpoints(HpDisplay.FLAT, 15, 30, true));
		assertEquals("15 / 30 (50.0%)", BarText.hitpoints(HpDisplay.BOTH, 15, 30, true));
	}

	@Test
	public void markerOnlyOnNpcsIHaveHit()
	{
		BarData hit = BarData.builder().name("Goblin").engaged(true).build();
		BarData notHit = BarData.builder().name("Goblin").build();
		assertEquals("*", BarText.text(BarText.Field.MARKER, hit, HpDisplay.BOTH));
		assertEquals("", BarText.text(BarText.Field.MARKER, notHit, HpDisplay.BOTH));
	}

	@Test
	public void separators()
	{
		assertEquals("", BarText.separator(BarText.Field.MARKER, BarText.Field.NAME));
		assertEquals("  ", BarText.separator(BarText.Field.NAME, BarText.Field.HP));
		assertEquals(" ", BarText.separator(BarText.Field.NAME, BarText.Field.LEVEL));
	}

	@Test
	public void queuedTextModes()
	{
		BarData bar = BarData.builder().name("Vasa").currentHp(100).maxHp(200).hitpointsKnown(true).queuedDamage(25)
			.partyQueued(Arrays.asList(new BarData.QueuedPart(12, 0), new BarData.QueuedPart(8, 1))).build();
		BarAppearance combined = BarAppearance.builder().textColor(Color.WHITE).queuedColor(QUEUED).showQueued(true)
			.showParty(true).queuedText(QueuedTextMode.COMBINED).queuedTextColored(true).build();
		assertEquals("-45", BarText.text(BarText.Field.QUEUED, bar, combined));
		assertEquals(QUEUED, BarText.queuedParts(bar, combined).get(0).color);

		assertEquals("-25", BarText.text(BarText.Field.QUEUED, bar, combined.toBuilder().queuedText(QueuedTextMode.MINE).build()));
		assertEquals("-20", BarText.text(BarText.Field.QUEUED, bar, combined.toBuilder().queuedText(QueuedTextMode.PARTY).build()));

		BarAppearance separate = combined.toBuilder().queuedText(QueuedTextMode.SEPARATE).build();
		List<BarText.Part> parts = BarText.queuedParts(bar, separate);
		assertEquals("-25 -12 -8", BarText.text(BarText.Field.QUEUED, bar, separate));
		assertEquals(PartyColors.PALETTE[1], parts.get(2).color);

		BarAppearance hidden = combined.toBuilder().showQueued(false).showParty(false).build();
		assertEquals("", BarText.text(BarText.Field.QUEUED, bar, hidden));
	}
}
