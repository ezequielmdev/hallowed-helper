package com.ck8.sepulchremaster.i18n;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Supported interface languages matching the 7-language pattern of Ironman Helper.
 */
@Getter
@RequiredArgsConstructor
public enum PluginLanguage
{
	EN("English (US / UK / AU)", "/com/ck8/sepulchremaster/flag_us.png", false),
	ES("Español", "/com/ck8/sepulchremaster/flag_es.png", false),
	PT_BR("Português (BR)", "/com/ck8/sepulchremaster/flag_br.png", false),
	DE("Deutsch", "/com/ck8/sepulchremaster/flag_de.png", false),
	FR("Français", "/com/ck8/sepulchremaster/flag_fr.png", false),
	NL("Nederlands", "/com/ck8/sepulchremaster/flag_nl.png", false),
	JA("日本語 (Japanese)", "/com/ck8/sepulchremaster/flag_jp.png", true);

	private final String displayName;
	private final String flagResourcePath;
	private final boolean nonLatinScript;

	@Override
	public String toString()
	{
		return displayName;
	}
}
