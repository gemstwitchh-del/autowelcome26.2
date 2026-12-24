package net.toxiss.autowelcome;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** config/autowelcome.json, plus the list of players already welcomed. */
final class Settings {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path DIR = FabricLoader.getInstance().getConfigDir();
	private static final Path FILE = DIR.resolve("autowelcome.json");
	private static final Path WELCOMED = DIR.resolve("autowelcome-welcomed.txt");

	boolean enabled = true;
	/** Only act on these domains (and their subdomains). Empty list = every server. */
	List<String> servers = new ArrayList<>(List.of("toxiss.net"));
	/** Logs every server message, to diagnose a message that isn't detected. */
	boolean debug = false;

	static Settings load() {
		if (Files.exists(FILE)) {
			try {
				Settings s = GSON.fromJson(Files.readString(FILE), Settings.class);
				if (s != null) {
					if (s.servers == null) s.servers = new ArrayList<>();
					return s;
				}
			} catch (Exception e) {
				AutoWelcomeClient.LOG.error("Bad config file, auto welcome is off until it is fixed", e);
				Settings off = new Settings();
				off.enabled = false;
				return off; // don't overwrite the user's file
			}
		}
		Settings s = new Settings();
		s.save();
		return s;
	}

	void save() {
		try {
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException e) {
			AutoWelcomeClient.LOG.error("Could not save config", e);
		}
	}

	boolean allows(String address) {
		if (servers.isEmpty()) return true;
		String host = address.toLowerCase(Locale.ROOT).replaceFirst(":\\d+$", "").replaceFirst("\\.$", "");
		return servers.stream()
				.map(s -> s.toLowerCase(Locale.ROOT).trim())
				.anyMatch(s -> host.equals(s) || host.endsWith("." + s));
	}

	static Set<String> loadWelcomed() {
		try {
			return Files.exists(WELCOMED) ? new HashSet<>(Files.readAllLines(WELCOMED)) : new HashSet<>();
		} catch (IOException e) {
			AutoWelcomeClient.LOG.error("Could not read welcomed list", e);
			return new HashSet<>();
		}
	}

	static void remember(String key) {
		try {
			Files.writeString(WELCOMED, key + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			AutoWelcomeClient.LOG.error("Could not save welcomed player", e);
		}
	}
}
