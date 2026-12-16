package com.fantikolistik.feature;

import org.lwjgl.glfw.GLFW;

/** Бинд: код >= 1000 означает кнопку мыши (код - 1000), -1 = не назначен. */
public class Bind {
	public int code;
	public boolean shift;
	private boolean was;

	public Bind(int code, boolean shift) {
		this.code = code;
		this.shift = shift;
	}

	public static boolean isDown(long window, int code) {
		if (code < 0) return false;
		if (code >= 1000) return GLFW.glfwGetMouseButton(window, code - 1000) == GLFW.GLFW_PRESS;
		return GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
	}

	public static boolean shiftDown(long window) {
		return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
				|| GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
	}

	/** true один раз в момент нажатия. */
	public boolean pressedEdge(long window) {
		if (code < 0) {
			was = false;
			return false;
		}
		boolean down = isDown(window, code) && (!shift || shiftDown(window));
		boolean edge = down && !was;
		was = down;
		return edge;
	}

	public String display() {
		if (code < 0) return "NONE";
		return (shift ? "SHIFT+" : "") + keyName(code);
	}

	public static String keyName(int code) {
		if (code < 0) return "NONE";
		if (code >= 1000) {
			return switch (code - 1000) {
				case 0 -> "LMB";
				case 1 -> "RMB";
				case 2 -> "MMB";
				default -> "MOUSE" + (code - 999);
			};
		}
		if ((code >= 65 && code <= 90) || (code >= 48 && code <= 57)) return String.valueOf((char) code);
		if (code >= 290 && code <= 314) return "F" + (code - 289);
		return switch (code) {
			case 32 -> "SPACE";
			case 257 -> "ENTER";
			case 258 -> "TAB";
			case 259 -> "BACKSPACE";
			case 260 -> "INSERT";
			case 261 -> "DELETE";
			case 262 -> "RIGHT";
			case 263 -> "LEFT";
			case 264 -> "DOWN";
			case 265 -> "UP";
			case 266 -> "PGUP";
			case 267 -> "PGDN";
			case 268 -> "HOME";
			case 269 -> "END";
			case 280 -> "CAPS";
			case 341, 345 -> "CTRL";
			case 342, 346 -> "ALT";
			case 96 -> "`";
			case 45 -> "-";
			case 61 -> "=";
			case 91 -> "[";
			case 93 -> "]";
			case 59 -> ";";
			case 39 -> "'";
			case 44 -> ",";
			case 46 -> ".";
			case 47 -> "/";
			case 92 -> "\\";
			default -> "KEY" + code;
		};
	}
}
