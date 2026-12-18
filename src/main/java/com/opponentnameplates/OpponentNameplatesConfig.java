package com.opponentnameplates;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

/**
 * Every setting. Behaviour shows in RuneLite's settings panel; the look is hidden there and edited in the side panel.
 * Never rename a key without a migration.
 */
@ConfigGroup(OpponentNameplatesConfig.GROUP)
public interface OpponentNameplatesConfig extends Config
{
	String GROUP = "opponentnameplates";
	String BREAKPOINTS_KEY = "breakpoints";
	String ALLOW_KEY = "nameplateAllowList";
	String DENY_KEY = "nameplateDenyList";
	String SHOW_SIDE_PANEL_KEY = "showSidePanel";
	int MIN_WIDTH = 20;
	int MAX_WIDTH = 200;
	int MIN_HEIGHT = 2;
	int MAX_HEIGHT = 30;
	int MAX_OFFSET = 100;

	// Notes: RuneLite has no text-only setting, but draws a setting of a type it doesn't know (void) as its label
	// alone, and skips it when saving defaults. Labels accept HTML, so the text can wrap.
	String NOTE_STYLE = "<html><div style='width:165px'>";

	@ConfigSection(name = "Styling", description = "How the nameplates look", position = 5)
	String STYLING = "styling";

	@ConfigSection(name = "Which NPCs", description = "Which NPCs get a nameplate, and for how long", position = 10)
	String NPCS = "npcs";

	@ConfigSection(name = "Players", description = "Nameplates over you and other players", position = 20)
	String PLAYERS = "players";

	@ConfigSection(name = "Game's HP bars", description = "The game's own overhead health bars", position = 30)
	String GAME_BARS = "gameBars";

	@ConfigSection(name = "Queued damage", description = "Damage on its way that hasn't landed yet", position = 50)
	String QUEUED = "queued";

	@ConfigSection(name = "Breakpoints", description = "Marks on the nameplate at set percentages", position = 60,
		closedByDefault = true)
	String BREAKPOINTS = "breakpointsSection";

	// General

	@ConfigItem(keyName = "nameplates", name = "NPC nameplates", description = "Bars over NPCs in the game world",
		position = 1)
	default boolean nameplates()
	{
		return true;
	}

	@ConfigItem(keyName = "playerNameplates", name = "Player nameplates",
		description = "Bars over you and other players, as set under Players", position = 2)
	default boolean playerNameplates()
	{
		return true;
	}

	@ConfigItem(keyName = "preview", name = "Preview",
		description = "Show a sample nameplate over your character so you can style it outside combat. The look is set"
			+ " in the side panel.", position = 3)
	default boolean preview()
	{
		return false;
	}

	@ConfigItem(keyName = SHOW_SIDE_PANEL_KEY, name = "Show side panel",
		description = "Show the nameplate icon in RuneLite's sidebar. Turn off once the nameplates look how you want; the"
			+ " look is kept.", position = 4)
	default boolean showSidePanel()
	{
		return true;
	}

	// Styling: edited in the side panel

	@ConfigItem(
		keyName = "stylingNote",
		name = NOTE_STYLE + "Colours, text, size and position are set in the <b>Opponent Nameplates side panel</b>:"
			+ " click the nameplate icon in RuneLite's sidebar. If it isn't there, turn on Show side panel.</div></html>",
		description = "The side panel has themes, colour pickers and a text placement picker",
		position = 1,
		section = STYLING
	)
	default void stylingNote()
	{
	}

	// Which NPCs

	@ConfigItem(keyName = "nameplateShowFor", name = "Show on", description = "Which NPCs get a nameplate, before the"
		+ " lists below. My target: only the NPC you're attacking. Fighting me: NPCs you've attacked or that have attacked"
		+ " you. Coming for me: also NPCs on their way to attack you. Been hit: any NPC whose health bar the game has shown."
		+ " All: every attackable NPC. Bosses on the game's boss bar count as fighting you.", position = 1, section = NPCS)
	default NameplateTarget nameplateShowFor()
	{
		return NameplateTarget.FIGHTING;
	}

	@ConfigItem(keyName = "nameplateHover", name = "Also show on hover",
		description = "Show the nameplate of the attackable NPC under the mouse, even at full HP", position = 2,
		section = NPCS)
	default boolean nameplateHover()
	{
		return false;
	}

	@ConfigItem(keyName = "nameplateHideFull", name = "Hide at full HP",
		description = "Hide nameplates of NPCs that haven't been damaged, unless you're attacking them", position = 3,
		section = NPCS)
	default boolean nameplateHideFull()
	{
		return false;
	}

	@Range(min = 1, max = 60)
	@Units(Units.SECONDS)
	@ConfigItem(keyName = "keepSeconds", name = "Keep for",
		description = "How long an NPC counts as fighting you after the fight stops", position = 4, section = NPCS)
	default int keepSeconds()
	{
		return 3;
	}

	@ConfigItem(keyName = "nameplateDeath", name = "On death",
		description = "When an NPC dies: fade its nameplate out, hide it at once, or keep it at 0% until it despawns",
		position = 5, section = NPCS)
	default DeathMode nameplateDeath()
	{
		return DeathMode.FADE;
	}

	@Range(min = 100, max = 5000)
	@Units(Units.MILLISECONDS)
	@ConfigItem(keyName = "nameplateFadeMs", name = "Fade time", description = "How long a dead NPC's nameplate takes"
		+ " to fade out", position = 6, section = NPCS)
	default int nameplateFadeMs()
	{
		return 1000;
	}

	@ConfigItem(keyName = ALLOW_KEY, name = "Only show for", description = NpcFilter.HELP + ". Empty shows everyone.",
		position = 7, section = NPCS)
	default String nameplateAllowList()
	{
		return "";
	}

	@ConfigItem(keyName = DENY_KEY, name = "Never show for", description = NpcFilter.HELP, position = 8,
		section = NPCS)
	default String nameplateDenyList()
	{
		return "";
	}

	// Players

	@ConfigItem(keyName = "nameplateSelf", name = "Show on me", description = "A nameplate over your character, with"
		+ " your exact HP", position = 1, section = PLAYERS)
	default boolean nameplateSelf()
	{
		return false;
	}

	@ConfigItem(keyName = "nameplateSelfShow", name = "Show mine",
		description = "Always, while the game shows your health bar (in combat), or below full HP", position = 2,
		section = PLAYERS)
	default SelfNameplateMode nameplateSelfShow()
	{
		return SelfNameplateMode.IN_COMBAT;
	}

	@ConfigItem(keyName = "nameplateOthers", name = "Other players",
		description = "Other players get a nameplate while the game shows their health bar. Where players can be"
			+ " attacked, only RuneLite party members do.", position = 3, section = PLAYERS)
	default OtherPlayersMode nameplateOthers()
	{
		return OtherPlayersMode.OFF;
	}

	// Game's HP bars

	@ConfigItem(keyName = "hideGameHpBars", name = "Hide the game's HP bars",
		description = "Hide the game's overhead health bars while nameplates are on, so they don't show twice",
		position = 1, section = GAME_BARS)
	default boolean hideGameHpBars()
	{
		return true;
	}

	@ConfigItem(keyName = "keepNpcGameHpBars", name = "Keep on other NPCs",
		description = "NPCs without a nameplate, such as ones other players are fighting, still show the game's bar",
		position = 2, section = GAME_BARS)
	default boolean keepNpcGameHpBars()
	{
		return true;
	}

	@ConfigItem(keyName = "keepMyGameHpBar", name = "Keep mine",
		description = "Still show the game's bar over you, unless you have a nameplate", position = 3,
		section = GAME_BARS)
	default boolean keepMyGameHpBar()
	{
		return true;
	}

	@ConfigItem(keyName = "keepPlayersGameHpBars", name = "Keep other players'",
		description = "Still show the game's bar over other players without a nameplate", position = 4,
		section = GAME_BARS)
	default boolean keepPlayersGameHpBars()
	{
		return true;
	}

	// Queued damage

	@ConfigItem(keyName = "queuedDamage", name = "Show my queued damage",
		description = "Show the damage of your attacks that haven't landed yet", position = 1, section = QUEUED)
	default boolean queuedDamage()
	{
		return true;
	}

	@ConfigItem(keyName = "partyQueuedDamage", name = "Show party queued damage",
		description = "Show the queued damage of RuneLite party members running Opponent Nameplates", position = 2,
		section = QUEUED)
	default boolean partyQueuedDamage()
	{
		return true;
	}

	@ConfigItem(keyName = "shareQueuedDamage", name = "Share my queued damage",
		description = "Send your queued damage to your RuneLite party, so members running Opponent Nameplates see it",
		position = 3, section = QUEUED)
	default boolean shareQueuedDamage()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "queuedDamageColor", name = "Queued colour", description = "Colour of your queued damage",
		position = 4, hidden = true)
	default Color queuedDamageColor()
	{
		return new Color(255, 176, 0);
	}

	@Alpha
	@ConfigItem(keyName = "partyColor", name = "Party colour",
		description = "One colour for party members' queued damage; unset gives each member their own", position = 5,
		hidden = true)
	default Color partyColor()
	{
		return null;
	}

	@ConfigItem(keyName = "queuedPosition", name = "Queued text", description = "Where the queued damage text goes",
		position = 6, hidden = true)
	default TextPosition queuedPosition()
	{
		return TextPosition.HIDDEN;
	}

	@ConfigItem(keyName = "queuedText", name = "Text shows",
		description = "Your queued damage, the party's, both added up or both apart", position = 7, hidden = true)
	default QueuedTextMode queuedText()
	{
		return QueuedTextMode.COMBINED;
	}

	@ConfigItem(keyName = "queuedTextColored", name = "Coloured queued text",
		description = "Queued damage text in the queued and party colours, instead of the text colour", position = 8,
		hidden = true)
	default boolean queuedTextColored()
	{
		return true;
	}

	// Breakpoints

	@ConfigItem(keyName = BREAKPOINTS_KEY, name = "Breakpoints",
		description = "One NPC per line: a name or NPC ID, a colon, then percentages. For example \"Vorkath: 50\" or"
			+ " \"12345: 75, 50, 25\".", position = 1, section = BREAKPOINTS)
	default String breakpoints()
	{
		return "";
	}

	// Position and size (side panel)

	@ConfigItem(keyName = "nameplateAnchor", name = "Anchor", description = "Where on the NPC", position = 1,
		hidden = true)
	default NameplateAnchor nameplateAnchor()
	{
		return NameplateAnchor.HP_BAR;
	}

	@Range(min = -MAX_OFFSET, max = MAX_OFFSET)
	@ConfigItem(keyName = "nameplateOffset", name = "Offset", description = "Pixels up", position = 2, hidden = true)
	default int nameplateOffset()
	{
		return 0;
	}

	@Range(min = MIN_WIDTH, max = MAX_WIDTH)
	@ConfigItem(keyName = "nameplateWidth", name = "Width", description = "Pixels", position = 3, hidden = true)
	default int nameplateWidth()
	{
		return 60;
	}

	@Range(min = MIN_HEIGHT, max = MAX_HEIGHT)
	@ConfigItem(keyName = "nameplateHeight", name = "Height", description = "Pixels", position = 4, hidden = true)
	default int nameplateHeight()
	{
		return 8;
	}

	@ConfigItem(keyName = "nameplateAutoSize", name = "Auto size", description = "Grow to fit text", position = 5,
		hidden = true)
	default boolean nameplateAutoSize()
	{
		return true;
	}

	@ConfigItem(keyName = "nameplateStack", name = "Stack", description = "Stack on shared tiles", position = 6,
		hidden = true)
	default boolean nameplateStack()
	{
		return true;
	}

	@ConfigItem(keyName = "nameplateClearIcons", name = "Keep clear of overhead icons",
		description = "Move a nameplate that would cover a protection prayer or skull icon", position = 7,
		hidden = true)
	default boolean nameplateClearIcons()
	{
		return true;
	}

	@ConfigItem(keyName = "nameplateSelfOwnSize", name = "Own position and size",
		description = "Player nameplates use their own anchor, offset and size", position = 8, hidden = true)
	default boolean nameplateSelfOwnSize()
	{
		return false;
	}

	@ConfigItem(keyName = "nameplateSelfAnchor", name = "Players' anchor", description = "Where on the player",
		position = 9, hidden = true)
	default NameplateAnchor nameplateSelfAnchor()
	{
		return NameplateAnchor.HP_BAR;
	}

	@Range(min = -MAX_OFFSET, max = MAX_OFFSET)
	@ConfigItem(keyName = "nameplateSelfOffset", name = "Players' offset", description = "Pixels up", position = 10,
		hidden = true)
	default int nameplateSelfOffset()
	{
		return 0;
	}

	@Range(min = MIN_WIDTH, max = MAX_WIDTH)
	@ConfigItem(keyName = "nameplateSelfWidth", name = "Players' width", description = "Pixels", position = 11,
		hidden = true)
	default int nameplateSelfWidth()
	{
		return 60;
	}

	@Range(min = MIN_HEIGHT, max = MAX_HEIGHT)
	@ConfigItem(keyName = "nameplateSelfHeight", name = "Players' height", description = "Pixels", position = 12,
		hidden = true)
	default int nameplateSelfHeight()
	{
		return 8;
	}

	@ConfigItem(keyName = "nameplateSelfAutoSize", name = "Players' auto size", description = "Grow to fit text",
		position = 13, hidden = true)
	default boolean nameplateSelfAutoSize()
	{
		return true;
	}

	// Colours and shape (side panel)

	@ConfigItem(keyName = "shape", name = "Shape", description = "Bar shape", position = 20, hidden = true)
	default BarShape shape()
	{
		return BarShape.OLD_SCHOOL;
	}

	@ConfigItem(keyName = "colorMode", name = "Colour mode",
		description = "One health colour, or a gradient to the low health colour as health drops", position = 21,
		hidden = true)
	default ColorMode colorMode()
	{
		return ColorMode.SOLID;
	}

	@Alpha
	@ConfigItem(keyName = "healthColor", name = "Health", description = "Health colour", position = 22, hidden = true)
	default Color healthColor()
	{
		return new Color(0, 146, 54, 230);
	}

	@Alpha
	@ConfigItem(keyName = "lowHealthColor", name = "Low health", description = "Gradient colour near 0 HP",
		position = 23, hidden = true)
	default Color lowHealthColor()
	{
		return new Color(220, 30, 30);
	}

	@Alpha
	@ConfigItem(keyName = "backgroundColor", name = "Missing health", description = "Colour of the health that's gone",
		position = 24, hidden = true)
	default Color backgroundColor()
	{
		return new Color(102, 15, 16, 230);
	}

	@Alpha
	@ConfigItem(keyName = "borderColor", name = "Border", description = "Border colour", position = 25, hidden = true)
	default Color borderColor()
	{
		return new Color(0, 0, 0, 230);
	}

	@Range(max = 6)
	@ConfigItem(keyName = "borderWidth", name = "Border width", description = "Border thickness", position = 26,
		hidden = true)
	default int borderWidth()
	{
		return 1;
	}

	@Range(max = 10)
	@ConfigItem(keyName = "breakpointGap", name = "Breakpoint width",
		description = "Thickness of the line at each breakpoint; 0 hides them", position = 27, hidden = true)
	default int breakpointGap()
	{
		return 1;
	}

	@Alpha
	@ConfigItem(keyName = "breakpointColor", name = "Breakpoint colour",
		description = "Colour of the breakpoint lines. Fully see-through (the default) splits the bar into pieces"
			+ " instead.", position = 28, hidden = true)
	default Color breakpointColor()
	{
		return new Color(0, 0, 0, 0);
	}

	// Text (side panel)

	@ConfigItem(keyName = "namePosition", name = "Name", description = "Where the name goes", position = 40,
		hidden = true)
	default TextPosition namePosition()
	{
		return TextPosition.HIDDEN;
	}

	@ConfigItem(keyName = "levelPosition", name = "Level", description = "Where the combat level goes", position = 41,
		hidden = true)
	default TextPosition levelPosition()
	{
		return TextPosition.HIDDEN;
	}

	@ConfigItem(keyName = "hpPosition", name = "HP", description = "Where the HP goes", position = 42, hidden = true)
	default TextPosition hpPosition()
	{
		return TextPosition.ABOVE_CENTER;
	}

	@ConfigItem(keyName = "markerPosition", name = "Hit marker",
		description = "Where the * goes on NPCs you've hit", position = 43, hidden = true)
	default TextPosition markerPosition()
	{
		return TextPosition.ABOVE_CENTER;
	}

	@ConfigItem(keyName = "hpDisplay", name = "HP format", description = "HP as numbers, a percentage or both",
		position = 44, hidden = true)
	default HpDisplay hpDisplay()
	{
		return HpDisplay.PERCENTAGE;
	}

	@ConfigItem(keyName = "font", name = "Font", description = "Text font", position = 45, hidden = true)
	default BarFont font()
	{
		return BarFont.RUNESCAPE_SMALL;
	}

	@ConfigItem(keyName = "customFont", name = "Custom font",
		description = "Name of an installed font, used when Font is Custom", position = 46, hidden = true)
	default String customFont()
	{
		return "";
	}

	@Range(min = BarTextPainter.MIN_TEXT_SIZE, max = BarTextPainter.MAX_TEXT_SIZE)
	@ConfigItem(keyName = "nameTextSize", name = "Name size", description = "Size of the name, level and marker",
		position = 47, hidden = true)
	default int nameTextSize()
	{
		return 12;
	}

	@Range(min = BarTextPainter.MIN_TEXT_SIZE, max = BarTextPainter.MAX_TEXT_SIZE)
	@ConfigItem(keyName = "hpTextSize", name = "HP size", description = "Size of the HP text", position = 48,
		hidden = true)
	default int hpTextSize()
	{
		return 12;
	}

	@ConfigItem(keyName = "textColor", name = "Text colour", description = "Text colour", position = 49,
		hidden = true)
	default Color textColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(keyName = "textShadow", name = "Text shadow", description = "Shadow behind text", position = 50,
		hidden = true)
	default boolean textShadow()
	{
		return true;
	}
}
