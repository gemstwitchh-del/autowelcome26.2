package net.toxiss.autowelcome;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds first-time join announcements. The server splits the sentence over two lines
 * (next to the player's head), so the last few lines are joined before matching.
 * Plain Java on purpose, so it can be tested without Minecraft.
 */
public final class JoinDetector {
	private static final int WINDOW = 3;

	// Anchored at the start: "Bob: Steve has joined..." typed in chat will not match.
	// The optional dot is the prefix of Bedrock players (".Name").
	private static final Pattern FIRST_JOIN = Pattern.compile(
			"^(\\.?[A-Za-z0-9_]{2,16}) has joined the server for the first time!",
			Pattern.CASE_INSENSITIVE);

	private static final Pattern COLOR_CODES = Pattern.compile("§.");
	private static final Pattern TIMESTAMP = Pattern.compile("^\\s*\\[\\d{1,2}:\\d{2}(:\\d{2})?\\]");
	// Head pixels, bullets, arrows and padding before the text.
	private static final Pattern LEADING_DECORATION = Pattern.compile("^[^A-Za-z0-9_.<\\[(]+");

	private final Deque<String> recent = new ArrayDeque<>();

	/** Feed every server message here. Returns the new player's name when one is announced. */
	public Optional<String> accept(String message) {
		Optional<String> found = Optional.empty();
		for (String raw : message.split("\n")) {
			Optional<String> name = acceptLine(clean(raw));
			if (name.isPresent()) found = name;
		}
		return found;
	}

	public void reset() {
		recent.clear();
	}

	private Optional<String> acceptLine(String line) {
		if (line.isEmpty()) return Optional.empty();
		recent.addLast(line);
		if (recent.size() > WINDOW) recent.removeFirst();

		String[] lines = recent.toArray(new String[0]);
		// Try the newest line alone, then with one and two lines before it.
		for (int start = lines.length - 1; start >= 0; start--) {
			StringBuilder joined = new StringBuilder(lines[start]);
			for (int i = start + 1; i < lines.length; i++) joined.append(' ').append(lines[i]);
			Matcher m = FIRST_JOIN.matcher(joined);
			if (m.find()) {
				recent.clear(); // one announcement, one result
				return Optional.of(m.group(1));
			}
		}
		return Optional.empty();
	}

	static String clean(String raw) {
		String s = COLOR_CODES.matcher(raw).replaceAll("");
		s = TIMESTAMP.matcher(s).replaceFirst("");
		s = LEADING_DECORATION.matcher(s).replaceFirst("");
		return s.replaceAll("\\s+", " ").trim();
	}
}
