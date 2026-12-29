package com.ralostracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("RalosTracker")
public interface ralostrackerConfig extends Config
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