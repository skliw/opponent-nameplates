package com.opponentnameplates;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Map;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.PlayerDespawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.HitsplatID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.party.WSClient;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Opponent Nameplates",
	description = "Customizable health bars over the NPCs you fight, yourself and your party, in the game world",
	tags = {"combat", "health", "hitpoints", "hp", "bar", "nameplate", "npc", "overhead", "pvm", "overlay"}
)
public class OpponentNameplatesPlugin extends Plugin
{
	// A game tick is 600 milliseconds
	private static final int TICK_MS = 600;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OpponentNameplatesConfig config;

	@Inject
	private FightTracker tracker;

	@Inject
	private BossBar bossBar;

	@Inject
	private NpcHitpoints npcHitpoints;

	@Inject
	private GameHealthBars gameHealthBars;

	@Inject
	private ShapedBarRenderer renderer;

	@Inject
	private QueuedDamageTracker queuedDamage;

	@Inject
	private PartyQueuedDamage partyQueuedDamage;

	@Inject
	private XpMultipliers xpMultipliers;

	@Inject
	private WSClient wsClient;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ColorPickerManager colorPickerManager;

	private NameplateOverlay overlay;
	private StylePanel stylePanel;
	private NavigationButton navigationButton;
	private boolean navigationShown;

	@Getter(AccessLevel.PACKAGE)
	private volatile BarAppearance appearance;

	private volatile Map<String, float[]> breakpoints = Collections.emptyMap();

	// NPC lists, read from config; replaced (not changed) when edited
	@Getter(AccessLevel.PACKAGE)
	private volatile NpcFilter nameplateAllow = NpcFilter.EMPTY;
	@Getter(AccessLevel.PACKAGE)
	private volatile NpcFilter nameplateDeny = NpcFilter.EMPTY;
	// Changes identity whenever the lists change, so the overlay drops its cached decisions
	@Getter(AccessLevel.PACKAGE)
	private volatile Object nameplateLists = new Object();
	private String loadedAllow;
	private String loadedDeny;

	@Provides
	OpponentNameplatesConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(OpponentNameplatesConfig.class);
	}

	@Override
	protected void startUp()
	{
		appearance = BarAppearance.from(config);
		loadBreakpoints();
		loadLists();
		partyQueuedDamage.setSharing(config.shareQueuedDamage());
		xpMultipliers.load();
		wsClient.registerMessage(NameplatesQueuedHit.class);

		overlay = new NameplateOverlay(this, config, client, tracker, bossBar, npcHitpoints, renderer, gameHealthBars,
			queuedDamage, partyQueuedDamage);
		overlayManager.add(overlay);

		stylePanel = new StylePanel(config, configManager, colorPickerManager);
		navigationButton = NavigationButton.builder()
			.tooltip("Opponent Nameplates")
			.icon(createIcon())
			.priority(7)
			.panel(stylePanel)
			.build();
		updateNavigation();

		clientThread.invoke(() ->
		{
			// NPCs already there when the plugin starts
			if (client.getGameState() == GameState.LOGGED_IN && client.getTopLevelWorldView() != null)
			{
				for (NPC npc : client.getTopLevelWorldView().npcs())
				{
					overlay.addExisting(npc);
				}
			}
			updateGameHealthBars();
		});
	}

	@Override
	protected void shutDown()
	{
		wsClient.unregisterMessage(NameplatesQueuedHit.class);
		overlayManager.remove(overlay);
		NameplateOverlay old = overlay;
		overlay = null;
		clientToolbar.removeNavigation(navigationButton);
		navigationButton = null;
		navigationShown = false;
		stylePanel = null;
		clientThread.invoke(() ->
		{
			old.clear();
			tracker.clear();
			queuedDamage.reset();
			partyQueuedDamage.clear();
			gameHealthBars.setHidden(false);
		});
	}

	/**
	 * Show or hide the side panel's icon, as set.
	 */
	private synchronized void updateNavigation()
	{
		boolean show = config.showSidePanel();
		if (navigationButton == null || show == navigationShown)
		{
			return;
		}
		navigationShown = show;
		if (show)
		{
			clientToolbar.addNavigation(navigationButton);
		}
		else
		{
			clientToolbar.removeNavigation(navigationButton);
		}
	}

	/**
	 * Profiles have their own settings.
	 */
	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		updateNavigation();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!OpponentNameplatesConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		appearance = BarAppearance.from(config);
		loadLists();
		partyQueuedDamage.setSharing(config.shareQueuedDamage());
		if (OpponentNameplatesConfig.BREAKPOINTS_KEY.equals(event.getKey()))
		{
			loadBreakpoints();
		}
		if (OpponentNameplatesConfig.SHOW_SIDE_PANEL_KEY.equals(event.getKey()))
		{
			updateNavigation();
		}
		clientThread.invoke(this::updateGameHealthBars);
		StylePanel panel = stylePanel;
		if (panel != null)
		{
			panel.settingChanged(event.getKey());
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case HOPPING:
			case LOGIN_SCREEN:
				tracker.clear();
				queuedDamage.reset();
				partyQueuedDamage.clear();
				if (overlay != null)
				{
					overlay.clear();
				}
				break;
			case LOGGED_IN:
				updateGameHealthBars();
				break;
			default:
				break;
		}
	}

	// Combat events feed the tracker

	@Subscribe
	public void onInteractingChanged(InteractingChanged event)
	{
		tracker.onInteractingChanged(event.getSource(), event.getTarget());
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		tracker.onAnimationChanged(event.getActor());
		queuedDamage.onAnimationChanged(event.getActor());
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		tracker.onHitsplat(event.getActor(), event.getHitsplat().isMine());
		queuedDamage.onHitsplat(event.getActor(), event.getHitsplat().isMine(), event.getHitsplat().getAmount(),
			event.getHitsplat().getHitsplatType() == HitsplatID.HEAL);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		tracker.onGameTick(config.keepSeconds() * 1000 / TICK_MS);
		queuedDamage.onGameTick();
		partyQueuedDamage.onGameTick();
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		queuedDamage.onStatChanged(event.getSkill(), event.getXp());
	}

	@Subscribe
	public void onNameplatesQueuedHit(NameplatesQueuedHit update)
	{
		// Party messages can arrive off the client thread
		clientThread.invokeLater(() -> partyQueuedDamage.onUpdate(update));
	}

	@Subscribe
	public void onPlayerDespawned(PlayerDespawned event)
	{
		queuedDamage.onDespawn(event.getPlayer());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (overlay != null)
		{
			overlay.add(event.getNpc());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		tracker.onDespawn(event.getNpc());
		queuedDamage.onDespawn(event.getNpc());
		partyQueuedDamage.onDespawn(event.getNpc());
		if (overlay != null)
		{
			overlay.remove(event.getNpc());
		}
	}

	boolean isPreview()
	{
		return config.preview();
	}

	/**
	 * @return true if this player is in the player's RuneLite party
	 */
	boolean isPartyMember(String name)
	{
		return partyQueuedDamage.isMember(name);
	}

	/**
	 * @return true if player nameplates are on and would show over the player or anyone else
	 */
	boolean playerNameplatesActive()
	{
		return config.playerNameplates() && (config.nameplateSelf() || config.nameplateOthers() != OtherPlayersMode.OFF);
	}

	/**
	 * @return the breakpoints set for this NPC, by ID or name
	 */
	float[] getBreakpoints(int npcId, String name)
	{
		return Breakpoints.find(breakpoints, npcId, name);
	}

	private void updateGameHealthBars()
	{
		gameHealthBars.setHidden(config.hideGameHpBars() && (config.nameplates() || playerNameplatesActive()));
	}

	private void loadBreakpoints()
	{
		breakpoints = Breakpoints.parse(config.breakpoints());
	}

	private void loadLists()
	{
		boolean changed = false;
		String text = config.nameplateAllowList();
		if (!text.equals(loadedAllow))
		{
			loadedAllow = text;
			nameplateAllow = NpcFilter.parse(text);
			changed = true;
		}
		text = config.nameplateDenyList();
		if (!text.equals(loadedDeny))
		{
			loadedDeny = text;
			nameplateDeny = NpcFilter.parse(text);
			changed = true;
		}
		if (changed)
		{
			nameplateLists = new Object();
		}
	}

	/**
	 * The sidebar icon: a small bar over a head, drawn so no image file is needed.
	 */
	private static BufferedImage createIcon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		try
		{
			g.setColor(Color.BLACK);
			g.fillRect(1, 1, 14, 5);
			g.setColor(new Color(0, 160, 60));
			g.fillRect(2, 2, 8, 3);
			g.setColor(new Color(150, 20, 20));
			g.fillRect(10, 2, 4, 3);
			g.setColor(new Color(200, 200, 200));
			g.fillOval(5, 8, 6, 6);
		}
		finally
		{
			g.dispose();
		}
		return image;
	}
}
