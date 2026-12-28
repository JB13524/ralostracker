
package com.RalosTracker;

import com.google.inject.Inject;
import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Actor;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.api.VarPlayer;

@Slf4j
@PluginDescriptor(
		name = "Ralos Tracker"
)
public class RalosTrackerPlugin extends Plugin
{
	@Inject
	private Client client;
	@Inject
	private RalosTrackerConfig config;

	private int previousSpecEnergy = -1;
	private int ralosHitCount = 0;
	private boolean trackingRalos = false;
	private Actor currentTarget;
	private int ralosAttackStartTick = -1;

	@Override
	protected void startUp() throws Exception
	{
		log.info("Ralos Tracker started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("Ralos Tracker stopped!");
	}

	@Provides
	RalosTrackerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RalosTrackerConfig.class);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		int currentEnergy = client.getVarpValue(
				VarPlayer.SPECIAL_ATTACK_PERCENT
		);

		if (previousSpecEnergy != -1
				&& currentEnergy < previousSpecEnergy)
		{
			Actor target = client.getLocalPlayer().getInteracting();

			if (target != null)
			{
				currentTarget = target;
				trackingRalos = true;
				ralosHitCount = 0;
				ralosAttackStartTick = client.getTickCount();

				log.info("Possible Ralos special detected!");
			}
		}

		previousSpecEnergy = currentEnergy;

		if (trackingRalos &&
				client.getTickCount() - ralosAttackStartTick > 5)
		{
			log.info("Ralos result: {}/2", ralosHitCount);
			trackingRalos = false;
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!trackingRalos)
		{
			return;
		}

		if (event.getActor() != currentTarget)
		{
			return;
		}

		int damage = event.getHitsplat().getAmount();

		if (damage > 0)
		{
			ralosHitCount++;

			log.info("Ralos hit: {}/2 (Damage: {})", ralosHitCount, damage);
		}
		else
		{
			log.info("Ralos hit splat was zero damage - not counted");
		}

		if (ralosHitCount == 2)
		{
			trackingRalos = false;

			log.info("Both Ralos hits detected!");

			playRalosSound();
		}
	}


	private void playRalosSound()
	{
		try
		{
			java.io.InputStream sound =
					getClass().getResourceAsStream("/ralos-hit.wav");

			if (sound == null)
			{
				log.warn("Ralos sound file not found!");
				return;
			}

			javax.sound.sampled.AudioInputStream audio =
					javax.sound.sampled.AudioSystem.getAudioInputStream(sound);

			javax.sound.sampled.Clip clip =
					javax.sound.sampled.AudioSystem.getClip();

			clip.open(audio);

			// Get volume from plugin settings (0-100)
			int volume = Math.max(0, Math.min(100, config.soundVolume()));

			// Convert percentage to decibels
			float decibels = volume == 0
					? -80.0f
					: (float) (20.0 * Math.log10(volume / 100.0));

			javax.sound.sampled.FloatControl gain = (javax.sound.sampled.FloatControl)
							clip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);

			gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));

			clip.addLineListener(event ->
			{
				if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP)
				{
					clip.close();
				}
			});

			clip.start();
		}
		catch (Exception e)
		{
			log.error("Could not play Ralos sound", e);
		}
	}

}
