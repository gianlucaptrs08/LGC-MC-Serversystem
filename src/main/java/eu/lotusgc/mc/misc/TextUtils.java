package eu.lotusgc.mc.misc;

import java.util.ArrayList;
import java.util.List;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class TextUtils {
	
	private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
			.character(LegacyComponentSerializer.SECTION_CHAR)
			.hexColors()
			.useUnusualXRepeatedCharacterHexFormat()
			.build();
	
	public static Component toComponent(String text) {
		if(text == null) return null;
		return LEGACY.deserialize(text);
	}
	
	//item names and lore are italic by default, legacy names were not
	public static Component toItemComponent(String text) {
		if(text == null) return null;
		return LEGACY.deserialize(text).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
	}
	
	public static List<Component> toItemComponents(List<String> lines) {
		if(lines == null) return null;
		List<Component> components = new ArrayList<>();
		for(String line : lines) {
			components.add(toItemComponent(line));
		}
		return components;
	}
	
	public static String toLegacy(Component component) {
		if(component == null) return null;
		return LEGACY.serialize(component);
	}
	
	public static List<String> toLegacy(List<Component> components) {
		if(components == null) return null;
		List<String> lines = new ArrayList<>();
		for(Component component : components) {
			lines.add(toLegacy(component));
		}
		return lines;
	}
	
	public static String translateColors(char altColorChar, String text) {
		if(text == null) return null;
		char[] chars = text.toCharArray();
		for(int i = 0; i < chars.length - 1; i++) {
			if(chars[i] == altColorChar && "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx".indexOf(chars[i + 1]) > -1) {
				chars[i] = LegacyComponentSerializer.SECTION_CHAR;
				chars[i + 1] = Character.toLowerCase(chars[i + 1]);
			}
		}
		return new String(chars);
	}
	
	//#rrggbb -> §x§r§r§g§g§b§b
	public static String hexToLegacy(String hex) {
		StringBuilder sb = new StringBuilder();
		sb.append(LegacyComponentSerializer.SECTION_CHAR).append('x');
		for(char c : hex.substring(1).toLowerCase().toCharArray()) {
			sb.append(LegacyComponentSerializer.SECTION_CHAR).append(c);
		}
		return sb.toString();
	}

}
