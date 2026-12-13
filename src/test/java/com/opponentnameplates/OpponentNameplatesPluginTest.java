package com.opponentnameplates;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class OpponentNameplatesPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(OpponentNameplatesPlugin.class);
		RuneLite.main(args);
	}
}
