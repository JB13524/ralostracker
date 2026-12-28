package com.RalosTracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("RalosTracker")
public interface RalosTrackerConfig extends Config
{
	@ConfigItem(
			keyName = "soundVolume",
			name = "Sound volume",
			description = "Volume of the Ralos hit sound"
	)
	default int soundVolume()
	{
		return 50;
	}
}