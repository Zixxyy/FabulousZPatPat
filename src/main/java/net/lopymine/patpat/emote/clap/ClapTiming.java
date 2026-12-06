package net.lopymine.patpat.emote.clap;

public final class ClapTiming {
	public enum Grade { WEAK, GOOD, GREAT, LEGENDARY }

	public static final long CHARGE_MS = 2200;
	public static final long START_WINDOW_MS = 1200;
	public static final long RELEASE_GRACE_MS = 1100;
	public static final long SESSION_TIMEOUT_MS = 6500;

	private ClapTiming() {}

	public static Grade grade(long first, long second) {
		long error = Math.max(Math.abs(CHARGE_MS - first), Math.abs(CHARGE_MS - second));
		long skew = Math.abs(first - second);
		if (error <= 220 && skew <= 220) {
			return Grade.LEGENDARY;
		}
		if (error <= 420 && skew <= 400) {
			return Grade.GREAT;
		}
		if (error <= 650 && skew <= 650) {
			return Grade.GOOD;
		}
		return Grade.WEAK;
	}

}
