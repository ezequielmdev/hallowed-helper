package com.ck8.sepulchremaster;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Official RuneLite developer launcher for local testing with CK8 via manual Jagex Launcher / RuneLite Auth.
 * No credentials, tokens, or session data are ever requested, stored, or handled by this plugin.
 */
public class SepulchreMasterPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(SepulchreMasterPlugin.class);
		RuneLite.main(args);
	}
}
