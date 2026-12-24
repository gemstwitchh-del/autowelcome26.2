import net.toxiss.autowelcome.JoinDetector;

public class JoinDetectorTest {
	static void check(String expected, String... messages) {
		JoinDetector d = new JoinDetector();
		String got = null;
		int hits = 0;
		for (String m : messages) {
			var r = d.accept(m);
			if (r.isPresent()) { got = r.get(); hits++; }
		}
		if (!java.util.Objects.equals(expected, got) || hits > 1)
			throw new AssertionError(String.join(" | ", messages) + " -> " + got);
		System.out.println("ok " + got);
	}

	public static void main(String[] args) {
		check(".ItzRealKenz9817", "⬛⬛⬛ NEW PLAYER » #1588", "⬛⬛⬛", "⬛⬛⬛ .ItzRealKenz9817 has joined the",
				"⬛⬛⬛ Server for the first time!", "⬛⬛⬛ • Get reward: /welcome .ItzRealKenz9817");
		check("Steve", "███ NEW PLAYER » #2\n███ Steve has joined the\n███ Server for the first time!\n███");
		check("Alex_1", "[10:56:46] §6Alex_1 §7has joined the server for the first time!");
		check(null, "[+] Steve");
		check(null, "Steve joined the game");
		check(null, "Bob: Steve has joined the server for the first time!");
		check(null, "<Bob> Steve has joined the server for the first time!");
		check(null, "[VIP] Bob » Steve has joined the server for the first time!");
		check(null, "Bob: Steve has joined the", "Server for the first time!");
	}
}
