package com.fantikolistik.update;

import com.fantikolistik.FantikolistikClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Автообновление из GitHub Releases СВОЕГО репозитория.
 * 1) Проверяет последний релиз. 2) Скачивает jar во временную папку mods/.fantikolistik-update
 * и сверяет SHA-256 (если GitHub его указал). 3) При выходе из игры заменяет старый jar новым.
 */
public final class Updater {
	// Репозиторий, откуда берутся обновления
	private static final String OWNER = "pixie7224-ctrl";
	private static final String REPO = "fantikolistik-1.0.0.jar";
	private static final String MOD_ID = "fantikolistik";

	private static final String API = "https://api.github.com/repos/" + OWNER + "/" + REPO + "/releases/latest";
	private static final String ALLOWED_PREFIX = "https://github.com/" + OWNER + "/" + REPO + "/";
	private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

	private Updater() {}

	public static void check(boolean install, boolean verbose) {
		if (!RUNNING.compareAndSet(false, true)) return;
		Thread t = new Thread(() -> {
			try {
				run(install, verbose);
			} catch (Exception e) {
				FantikolistikClient.LOGGER.warn("Проверка обновлений не удалась: {}", e.toString());
				if (verbose) chat("§dFantikolistik§f: не удалось проверить обновления.");
			} finally {
				RUNNING.set(false);
			}
		}, "Fantikolistik-Updater");
		t.setDaemon(true);
		t.start();
	}

	private static void run(boolean install, boolean verbose) throws Exception {
		String current = currentVersion();
		if (current == null) return;

		HttpClient client = HttpClient.newBuilder()
				.followRedirects(HttpClient.Redirect.NORMAL)
				.connectTimeout(Duration.ofSeconds(10))
				.build();

		HttpRequest req = HttpRequest.newBuilder(URI.create(API))
				.header("Accept", "application/vnd.github+json")
				.header("User-Agent", "Fantikolistik-Updater")
				.timeout(Duration.ofSeconds(15))
				.GET().build();
		HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
		if (resp.statusCode() != 200) {
			FantikolistikClient.LOGGER.info("Релизов не найдено (HTTP {})", resp.statusCode());
			if (verbose) chat("§dFantikolistik§f: релизы не найдены.");
			return;
		}

		JsonObject rel = JsonParser.parseString(resp.body()).getAsJsonObject();
		String tag = rel.get("tag_name").getAsString();
		String latest = tag.startsWith("v") ? tag.substring(1) : tag;

		if (compare(latest, current) <= 0) {
			if (verbose) chat("§dFantikolistik§f: у тебя последняя версия (" + current + ").");
			return;
		}

		JsonObject asset = findJar(rel.getAsJsonArray("assets"));
		if (asset == null) return;
		String name = asset.get("name").getAsString();
		String url = asset.get("browser_download_url").getAsString();
		if (!url.startsWith(ALLOWED_PREFIX)) {
			FantikolistikClient.LOGGER.warn("Ссылка не из нашего репозитория, пропускаю: {}", url);
			return;
		}

		if (!install) {
			chat("§dFantikolistik§f: доступна версия §a" + latest + "§f (у тебя " + current + "). Включи настройку Install в Auto Update.");
			return;
		}

		Path dir = updateDir();
		Files.createDirectories(dir);
		Path done = dir.resolve(name);
		if (Files.exists(done)) {
			chat("§dFantikolistik§f: обновление §a" + latest + "§f уже скачано, применится при выходе из игры.");
			return;
		}

		chat("§dFantikolistik§f: скачиваю обновление §a" + latest + "§f...");
		Path tmp = dir.resolve(name + ".part");
		HttpRequest dlReq = HttpRequest.newBuilder(URI.create(url))
				.header("User-Agent", "Fantikolistik-Updater")
				.timeout(Duration.ofMinutes(2))
				.GET().build();
		HttpResponse<Path> dl = client.send(dlReq, HttpResponse.BodyHandlers.ofFile(tmp));
		if (dl.statusCode() != 200) {
			Files.deleteIfExists(tmp);
			chat("§dFantikolistik§f: ошибка скачивания (HTTP " + dl.statusCode() + ").");
			return;
		}

		JsonElement digest = asset.get("digest");
		if (digest != null && !digest.isJsonNull() && digest.getAsString().startsWith("sha256:")) {
			String expected = digest.getAsString().substring("sha256:".length());
			if (!expected.equalsIgnoreCase(sha256(tmp))) {
				Files.deleteIfExists(tmp);
				FantikolistikClient.LOGGER.warn("SHA-256 не совпал, обновление отклонено");
				chat("§dFantikolistik§f: проверка целостности не пройдена, обновление отменено.");
				return;
			}
		}

		Files.move(tmp, done, StandardCopyOption.REPLACE_EXISTING);
		chat("§dFantikolistik§f: обновление §a" + latest + "§f скачано, применится при выходе из игры.");
	}

	/** Вызывается при закрытии игры: ставит скачанное обновление на место старого jar. */
	public static void applyPending() {
		try {
			Path dir = updateDir();
			if (!Files.isDirectory(dir)) return;
			Path newJar = null;
			try (Stream<Path> s = Files.list(dir)) {
				for (Path p : (Iterable<Path>) s::iterator) {
					String n = p.getFileName().toString();
					if (n.endsWith(".jar") && !n.contains("sources")) newJar = p;
				}
			}
			if (newJar == null) return;

			Path oldJar = currentJar();
			if (oldJar == null) return;
			Path modsDir = oldJar.getParent();
			String current = currentVersion();
			String newName = newJar.getFileName().toString();
			if (current != null && compare(versionOf(newName), current) <= 0) {
				Files.deleteIfExists(newJar);
				return;
			}

			// Linux/macOS: можно заменить сразу. Windows: файл занят, поэтому делаем это после выхода.
			try {
				Files.delete(oldJar);
				Files.move(newJar, modsDir.resolve(newName), StandardCopyOption.REPLACE_EXISTING);
				return;
			} catch (Exception ignored) {
				// Windows: файл заблокирован
			}

			if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
				Path script = dir.resolve("apply-update.bat");
				String bat = "@echo off\r\n"
						+ "for /l %%i in (1,1,40) do (\r\n"
						+ "  del /f /q \"" + oldJar + "\" >nul 2>&1\r\n"
						+ "  if not exist \"" + oldJar + "\" (\r\n"
						+ "    move /y \"" + newJar + "\" \"" + modsDir + "\\\" >nul 2>&1\r\n"
						+ "    goto done\r\n"
						+ "  )\r\n"
						+ "  ping -n 3 127.0.0.1 >nul\r\n"
						+ ")\r\n"
						+ ":done\r\n"
						+ "del \"%~f0\"\r\n";
				Files.writeString(script, bat);
				new ProcessBuilder("cmd.exe", "/c", "start", "", "/min", script.toString()).start();
			}
		} catch (Exception e) {
			FantikolistikClient.LOGGER.warn("Не удалось применить обновление: {}", e.toString());
		}
	}

	// ---------- helpers ----------

	private static Path updateDir() {
		return FabricLoader.getInstance().getGameDir().resolve("mods").resolve(".fantikolistik-update");
	}

	private static String currentVersion() {
		return FabricLoader.getInstance().getModContainer(MOD_ID)
				.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse(null);
	}

	/** Путь к jar, из которого загружен мод (null в среде разработки). */
	private static Path currentJar() {
		try {
			ModContainer c = FabricLoader.getInstance().getModContainer(MOD_ID).orElse(null);
			if (c == null) return null;
			List<Path> paths = c.getOrigin().getPaths();
			if (paths.isEmpty()) return null;
			Path p = paths.get(0);
			return (Files.isRegularFile(p) && p.toString().endsWith(".jar")) ? p : null;
		} catch (Exception e) {
			return null;
		}
	}

	private static JsonObject findJar(JsonArray assets) {
		if (assets == null) return null;
		for (JsonElement el : assets) {
			JsonObject a = el.getAsJsonObject();
			String n = a.get("name").getAsString();
			if (n.endsWith(".jar") && !n.contains("sources")) return a;
		}
		return null;
	}

	private static String sha256(Path file) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		try (InputStream in = Files.newInputStream(file)) {
			byte[] buf = new byte[8192];
			int r;
			while ((r = in.read(buf)) > 0) md.update(buf, 0, r);
		}
		return HexFormat.of().formatHex(md.digest());
	}

	private static String versionOf(String fileName) {
		String s = fileName.replace(".jar", "");
		int i = s.indexOf('-');
		return i >= 0 ? s.substring(i + 1) : s;
	}

	static int compare(String a, String b) {
		int[] x = parts(a), y = parts(b);
		for (int i = 0; i < Math.max(x.length, y.length); i++) {
			int xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
			if (xi != yi) return Integer.compare(xi, yi);
		}
		return 0;
	}

	private static int[] parts(String v) {
		String[] s = v.split("[^0-9]+");
		return java.util.Arrays.stream(s).filter(t -> !t.isEmpty()).mapToInt(Integer::parseInt).toArray();
	}

	private static void chat(String msg) {
		MinecraftClient mc = MinecraftClient.getInstance();
		mc.execute(() -> {
			if (mc.player != null) mc.player.sendMessage(Text.literal(msg), false);
		});
	}
}
