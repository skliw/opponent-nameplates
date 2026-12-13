package com.opponentnameplates;

import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Draws one bar's body; text is drawn separately by {@link BarTextPainter}.
 */
interface BarRenderer
{
	/**
	 * @param bounds where to draw
	 * @param breakpoints ascending fractions between 0 and 1 to split the bar at; may be empty
	 */
	void render(Graphics2D g, Rectangle bounds, BarData bar, BarAppearance appearance, float[] breakpoints);
}
