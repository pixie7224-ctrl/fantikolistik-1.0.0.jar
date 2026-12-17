package com.fantikolistik.gui;

import com.fantikolistik.feature.Bind;
import com.fantikolistik.feature.Feature;
import com.fantikolistik.feature.FeatureManager;
import com.fantikolistik.feature.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Полупрозрачное меню на почти весь экран.
 * Ввод читается напрямую через GLFW, поэтому не зависит от изменений API экранов.
 */
public class ClickGuiScreen extends Screen {
	private static final int ACCENT = 0xFFB44CFF;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int TEXT = 0xFFE8E8F0;
	private static final int DIM = 0xFF9A9AB0;
	private static final int GREEN = 0xFF55FF77;
	private static final int RED = 0xFFFF5566;

	private static final int ROW = 11;
	private static final int CARD_W = 118;

	private final Screen parent;
	private Feature.Category tab = Feature.Category.COMBAT;

	private Feature listening;
	private boolean listeningMenu;

	private boolean prevL, prevR;
	private final boolean[] prevKeys = new boolean[GLFW.GLFW_KEY_LAST + 1];
	private final boolean[] prevMouse = new boolean[8];

	private String hoverDesc = "";
	private int scroll;
	private int contentH;

	public ClickGuiScreen(Screen parent) {
		super(Text.literal("Fantikolistik"));
		this.parent = parent;
		syncPrev();
	}

	public boolean isListening() {
		return listening != null || listeningMenu;
	}

	private static long win() {
		return MinecraftClient.getInstance().getWindow().getHandle();
	}

	private static boolean mouse(long w, int b) {
		return GLFW.glfwGetMouseButton(w, b) == GLFW.GLFW_PRESS;
	}

	private void syncPrev() {
		long w = win();
		prevL = mouse(w, 0);
		prevR = mouse(w, 1);
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			prevKeys[k] = GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS;
		}
		for (int b = 0; b < prevMouse.length; b++) prevMouse[b] = mouse(w, b);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return !isListening();
	}

	@Override
	public void close() {
		MinecraftClient.getInstance().setScreen(parent);
	}

	@Override
	public void removed() {
		FeatureManager.save();
	}

	private static boolean hit(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	/** Ждём нажатия клавиши/кнопки мыши для бинда. */
	private void capture(long w) {
		boolean done = false;
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			boolean d = GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS;
			if (d && !prevKeys[k] && !done) {
				if (k == GLFW.GLFW_KEY_LEFT_SHIFT || k == GLFW.GLFW_KEY_RIGHT_SHIFT) {
					// Shift сам по себе не бинд: ждём вторую клавишу (Shift+X)
				} else {
					done = true;
					applyBind(k, Bind.shiftDown(w), k == GLFW.GLFW_KEY_ESCAPE);
				}
			}
			prevKeys[k] = d;
		}
		for (int b = 0; b < prevMouse.length; b++) {
			boolean d = mouse(w, b);
			if (d && !prevMouse[b] && !done) {
				done = true;
				applyBind(1000 + b, Bind.shiftDown(w), false);
			}
			prevMouse[b] = d;
		}
	}

	private void applyBind(int code, boolean shift, boolean cancel) {
		Bind target = listeningMenu ? FeatureManager.MENU : (listening != null ? listening.bind : null);
		if (target != null && !cancel) {
			if (code == GLFW.GLFW_KEY_BACKSPACE || code == GLFW.GLFW_KEY_DELETE) {
				if (listeningMenu) {
					target.code = GLFW.GLFW_KEY_X;
					target.shift = true;
				} else {
					target.code = -1;
					target.shift = false;
				}
			} else {
				target.code = code;
				target.shift = shift;
			}
			FeatureManager.save();
		}
		listening = null;
		listeningMenu = false;
		syncPrev();
	}

	private int cardHeight(Feature f) {
		return 3 + 13 + ROW + f.settings.size() * ROW + 3;
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		long w = win();
		boolean l = mouse(w, 0), r = mouse(w, 1);
		boolean clickL = l && !prevL, clickR = r && !prevR;
		prevL = l;
		prevR = r;
		if (isListening()) {
			capture(w);
			clickL = false;
			clickR = false;
		}

		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		int W = this.width, H = this.height, m = 10;
		hoverDesc = "";

		// фон
		ctx.fill(m, m, W - m, H - m, 0xB0101018);
		ctx.fill(m, m, W - m, m + 2, ACCENT);

		// заголовок и вкладки
		ctx.drawTextWithShadow(tr, "Fantikolistik", m + 8, m + 9, ACCENT);
		int tx = m + 8 + tr.getWidth("Fantikolistik") + 16;
		for (Feature.Category c : Feature.Category.values()) {
			int tw = tr.getWidth(c.label) + 10;
			boolean sel = c == tab;
			boolean hov = hit(mx, my, tx, m + 5, tw, 16);
			ctx.fill(tx, m + 5, tx + tw, m + 21, sel ? 0xC0502A80 : (hov ? 0x80402060 : 0x60202030));
			ctx.drawTextWithShadow(tr, c.label, tx + 5, m + 9, sel ? WHITE : DIM);
			if (clickL && hov) { tab = c; scroll = 0; }
			tx += tw + 3;
		}

		// карточки функций (с прокруткой)
		int left = m + 8, top = m + 30, gap = 6;
		int viewTop = top, viewBottom = H - m - 32;
		int viewH = viewBottom - viewTop;
		int availW = W - 2 * m - 30;
		int cols = Math.max(1, (availW + gap) / (CARD_W + gap));
		int col = 0, x = left, y = top - scroll, rowH = 0;
		int cmy = (my >= viewTop && my < viewBottom) ? my : -10000;
		ctx.enableScissor(m + 2, viewTop, W - m - 2, viewBottom);
		for (Feature f : FeatureManager.in(tab)) {
			int h = cardHeight(f);
			if (col >= cols) {
				col = 0;
				x = left;
				y += rowH + gap;
				rowH = 0;
			}
			drawCard(ctx, tr, f, x, y, h, mx, cmy, clickL, clickR);
			x += CARD_W + gap;
			col++;
			rowH = Math.max(rowH, h);
		}
		contentH = (y + rowH) - (top - scroll);
		ctx.disableScissor();

		// прокрутка: стрелки ВВЕРХ/ВНИЗ, PgUp/PgDn или кнопки справа
		int maxScroll = Math.max(0, contentH - viewH);
		if (maxScroll > 0) {
			int bx = W - m - 16;
			boolean upHov = hit(mx, my, bx, viewTop, 12, 12);
			boolean downHov = hit(mx, my, bx, viewBottom - 12, 12, 12);
			ctx.fill(bx, viewTop, bx + 12, viewTop + 12, upHov ? 0xA0502A80 : 0x60202030);
			ctx.fill(bx, viewBottom - 12, bx + 12, viewBottom, downHov ? 0xA0502A80 : 0x60202030);
			ctx.drawTextWithShadow(tr, "^", bx + 4, viewTop + 2, WHITE);
			ctx.drawTextWithShadow(tr, "v", bx + 4, viewBottom - 10, WHITE);
			if (l && upHov) scroll -= 6;
			if (l && downHov) scroll += 6;
			if (!isListening()) {
				if (GLFW.glfwGetKey(w, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) scroll -= 6;
				if (GLFW.glfwGetKey(w, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS) scroll += 6;
				if (GLFW.glfwGetKey(w, GLFW.GLFW_KEY_PAGE_UP) == GLFW.GLFW_PRESS) scroll -= 30;
				if (GLFW.glfwGetKey(w, GLFW.GLFW_KEY_PAGE_DOWN) == GLFW.GLFW_PRESS) scroll += 30;
			}
			int trackTop = viewTop + 14, trackBottom = viewBottom - 14;
			int trackH = trackBottom - trackTop;
			int thumbH = Math.max(12, trackH * viewH / contentH);
			int thumbY = trackTop + (trackH - thumbH) * Math.max(0, Math.min(maxScroll, scroll)) / maxScroll;
			ctx.fill(bx + 4, thumbY, bx + 8, thumbY + thumbH, 0xC0B44CFF);
		}
		scroll = Math.max(0, Math.min(maxScroll, scroll));

		// нижняя панель
		int by = H - m - 14;
		String menuText = "Menu key: " + (listeningMenu ? "press a key..." : FeatureManager.MENU.display());
		int mw = tr.getWidth(menuText) + 10;
		boolean menuHov = hit(mx, my, m + 8, by - 2, mw, 12);
		ctx.fill(m + 8, by - 2, m + 8 + mw, by + 10, menuHov ? 0x80402060 : 0x60202030);
		ctx.drawTextWithShadow(tr, menuText, m + 13, by, listeningMenu ? ACCENT : TEXT);
		if (menuHov && clickL) {
			listeningMenu = true;
			listening = null;
			syncPrev();
		}
		if (menuHov && clickR) {
			FeatureManager.MENU.code = GLFW.GLFW_KEY_X;
			FeatureManager.MENU.shift = true;
			FeatureManager.save();
		}
		String hint = "LMB: toggle/change  RMB: clear/decrease  UP/DOWN: scroll  ESC: close";
		ctx.drawTextWithShadow(tr, hint, W - m - 8 - tr.getWidth(hint), by, DIM);
		if (!hoverDesc.isEmpty()) {
			ctx.drawTextWithShadow(tr, hoverDesc, m + 8, by - 14, TEXT);
		}
	}

	private void drawCard(DrawContext ctx, TextRenderer tr, Feature f, int x, int y, int h,
						  int mx, int my, boolean clickL, boolean clickR) {
		ctx.fill(x, y, x + CARD_W, y + h, 0x90202030);
		ctx.fill(x, y, x + 2, y + h, f.action ? ACCENT : (f.enabled ? GREEN : 0xFF404058));

		// заголовок: клик = включить/выключить (или выполнить действие)
		int hy = y + 3;
		boolean hov = hit(mx, my, x, hy, CARD_W, 13);
		if (hov) {
			ctx.fill(x + 2, hy, x + CARD_W, hy + 13, 0x30FFFFFF);
			hoverDesc = f.name + ": " + f.description;
		}
		ctx.drawTextWithShadow(tr, f.name, x + 6, hy + 3, WHITE);
		String st = f.action ? "RUN" : (f.enabled ? "ON" : "OFF");
		int stColor = f.action ? ACCENT : (f.enabled ? GREEN : RED);
		ctx.drawTextWithShadow(tr, st, x + CARD_W - 5 - tr.getWidth(st), hy + 3, stColor);
		if (hov && clickL) f.onPress();

		// бинд
		int by = hy + 13;
		boolean bhov = hit(mx, my, x, by, CARD_W, ROW);
		if (bhov) ctx.fill(x + 2, by, x + CARD_W, by + ROW, 0x30FFFFFF);
		boolean thisListening = listening == f;
		String bt = "Bind: " + (thisListening ? "press a key..." : f.bind.display());
		ctx.drawTextWithShadow(tr, bt, x + 6, by + 2, thisListening ? ACCENT : DIM);
		if (bhov && clickL) {
			listening = f;
			listeningMenu = false;
			syncPrev();
		}
		if (bhov && clickR) {
			f.bind.code = -1;
			f.bind.shift = false;
			FeatureManager.save();
		}

		// настройки
		int sy = by + ROW;
		for (Setting s : f.settings) {
			boolean shov = hit(mx, my, x, sy, CARD_W, ROW);
			if (shov) ctx.fill(x + 2, sy, x + CARD_W, sy + ROW, 0x30FFFFFF);
			String label = s.name + ": ";
			ctx.drawTextWithShadow(tr, label, x + 6, sy + 2, DIM);
			int vc = s.bool ? (s.on() ? GREEN : RED) : TEXT;
			ctx.drawTextWithShadow(tr, s.display(), x + 6 + tr.getWidth(label), sy + 2, vc);
			if (shov && clickL) { s.adjust(1); FeatureManager.save(); }
			if (shov && clickR) { s.adjust(-1); FeatureManager.save(); }
			sy += ROW;
		}
	}
}
