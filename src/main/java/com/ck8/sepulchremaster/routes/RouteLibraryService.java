package com.ck8.sepulchremaster.routes;

import com.ck8.sepulchremaster.i18n.PluginLanguage;
import java.util.List;
import java.util.stream.Collectors;
import javax.inject.Singleton;

/**
 * Clean single-route library per floor (F1-F5) matching the user's exact active tile pack.
 */
@Singleton
public class RouteLibraryService
{
	private final List<StaticRouteEntry> routesEn;
	private final List<StaticRouteEntry> routesPtBr;

	public RouteLibraryService()
	{
		this.routesEn = buildEnRoutes();
		this.routesPtBr = buildPtBrRoutes();
	}

	public List<StaticRouteEntry> getAllRoutes()
	{
		return routesEn;
	}

	public List<StaticRouteEntry> filterRoutes(Integer floorFilter, RouteFocus focusFilter)
	{
		return filterRoutes(floorFilter, focusFilter, PluginLanguage.EN);
	}

	public List<StaticRouteEntry> filterRoutes(Integer floorFilter, RouteFocus focusFilter, PluginLanguage lang)
	{
		List<StaticRouteEntry> source = (lang == PluginLanguage.PT_BR) ? routesPtBr : routesEn;
		return source.stream()
			.filter(r -> floorFilter == null || floorFilter == 0 || r.getFloorNumber() == floorFilter)
			.filter(r -> focusFilter == null || r.getFocus() == focusFilter)
			.collect(Collectors.toList());
	}

	private List<StaticRouteEntry> buildEnRoutes()
	{
		return List.of(
			StaticRouteEntry.builder()
				.id("f1-active")
				.floorNumber(1)
				.variantName("Floor 1 — Active Route (32 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.BEGINNER)
				.estimatedTileDistance(68)
				.requirements("52 Agility • Green = Safe | Yellow = Timing (tick perfect) | Red = Bolts")
				.numberedWaypoints(List.of(
					"1. Follow Green dashed tiles through opening Wizard Statues.",
					"2. Yellow 'tick perfect' tiles mark fast flame-clear jumps.",
					"3. Dodge solid Red Bolt True-Tiles and descend to Floor 2."
				))
				.obstacleExplanation("Gray tiles are subtle spacing guides (can be hidden via Custom Note Category).")
				.beginnerTip("Keep Run ON and watch your white Player True-Tile.")
				.intermediateTip("Chain clicks on 'tick perfect' tiles as soon as flames disappear.")
				.advancedTip("Skip Floor 1 coffins to bank maximum time for deeper floors.")
				.build(),

			StaticRouteEntry.builder()
				.id("f2-active")
				.floorNumber(2)
				.variantName("Floor 2 — Active Route (62 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.INTERMEDIATE)
				.estimatedTileDistance(86)
				.requirements("62 Agility • Labels: 'wait here', 'wait 1t', 'sword', 'tick perfect'")
				.numberedWaypoints(List.of(
					"1. Stop on 'wait here' and watch the 'sword' marker + solid Red Sword True-Tile.",
					"2. Pause 1 tick on 'wait 1t' before entering the bolt/flame corridor.",
					"3. Use Yellow 'tick perfect' tiles to chain clean skips to Floor 3 stairs."
				))
				.obstacleExplanation("Solid Red boxes are always active Bolts or Knight Swords.")
				.beginnerTip("Always step right behind the passing Knight Sword.")
				.intermediateTip("Use Gray spacing tiles to keep 2-tile run steps aligned.")
				.advancedTip("Hit 'tick perfect' tiles on the first clean tick.")
				.build(),

			StaticRouteEntry.builder()
				.id("f3-active")
				.floorNumber(3)
				.variantName("Floor 3 — Active Route (83 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.INTERMEDIATE)
				.estimatedTileDistance(118)
				.requirements("72 Agility • Green = Safe | Yellow = Timing ('tick perfect') | Gray = 2-Tile Guides")
				.numberedWaypoints(List.of(
					"1. Follow Green & Yellow tiles through the flame wing ('tick perfect' marks the tight jump).",
					"2. Use Gray 2-tile spacing guides to hop cleanly over Blue Teleporters.",
					"3. In the final hallway, dodge solid Red Bolt True-Tiles across the 3-wide Green/Yellow rows to Floor 4."
				))
				.obstacleExplanation("Gray spacing tiles align your 2-tile run jumps over traps.")
				.beginnerTip("Focus on solid Red Bolts first in the final corridor.")
				.intermediateTip("Keep your white Player True-Tile aligned with the Green/Yellow rows.")
				.advancedTip("No-stop clearance saves 15+ seconds per run.")
				.build(),

			StaticRouteEntry.builder()
				.id("f4-active")
				.floorNumber(4)
				.variantName("Floor 4 — Active Route (196 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.ADVANCED)
				.estimatedTileDistance(134)
				.requirements("82 Agility • Labels: 'fast', 'tick perfect', 'wait 1t if tick perfect', 'bank', 'FLOOR 5'")
				.numberedWaypoints(List.of(
					"1. Follow Green safe tiles and Yellow 'fast' / 'tick perfect' tiles through sword & portal lanes.",
					"2. On 'wait 1t if tick perfect', pause 1 tick if you arrived on-cycle so you stay synced.",
					"3. Follow Gray 2-tile guides and head to the 'FLOOR 5' stairs marker (or 'bank' if ending)."
				))
				.obstacleExplanation("Only Bolts & Knight Swords are solid Red—never confuse them with floor tiles.")
				.beginnerTip("Skip Floor 4 coffins if you have less than 2:30 left.")
				.intermediateTip("Toggle 'Show Custom Note Category' off if you want fewer Gray guides on screen.")
				.advancedTip("Use the 'fast' line once comfortable with sword timing.")
				.build(),

			StaticRouteEntry.builder()
				.id("f5-active")
				.floorNumber(5)
				.variantName("Floor 5 — Active Route (136 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.ADVANCED)
				.estimatedTileDistance(162)
				.requirements("92 Agility • Labels: 'rush', 'spam click', 'here', '8secs', '31secs'")
				.numberedWaypoints(List.of(
					"1. Start fast on Yellow 'rush' and align on 'here' markers.",
					"2. On 'spam click', rapidly click through the lightning/teleporter transition.",
					"3. Cross the final gauntlet using Green/Yellow safe rows while dodging solid Red Bolts to Grand Hallowed Coffin ('8secs' / '31secs' chest timings)."
				))
				.obstacleExplanation("Green = Safe, Yellow = Action/Timing, Gray = Guides, Solid Red = Bolts/Swords.")
				.beginnerTip("Skip side coffins until Phase 5 is consistent.")
				.intermediateTip("Keep your camera straight down the final bolt corridor.")
				.advancedTip("Watch '8secs' and '31secs' markers for optimal coffin looting.")
				.build()
		);
	}

	private List<StaticRouteEntry> buildPtBrRoutes()
	{
		return List.of(
			StaticRouteEntry.builder()
				.id("f1-active")
				.floorNumber(1)
				.variantName("Floor 1 — Sua Rota Ativa (32 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.BEGINNER)
				.estimatedTileDistance(68)
				.requirements("52 Agility • Verde = Seguro | Amarelo = Timing ('tick perfect') | Vermelho = Bolts")
				.numberedWaypoints(List.of(
					"1. Siga os tiles Verdes tracejados pelas Wizard Statues iniciais.",
					"2. Os tiles Amarelos 'tick perfect' marcam os saltos rápidos assim que o fogo apaga.",
					"3. Desvie dos quadrados Vermelhos sólidos (Bolts) e desça para o Floor 2."
				))
				.obstacleExplanation("Os tiles Cinzas são guias leves de espaçamento (podem ser ocultados em Show Custom Note Category).")
				.beginnerTip("Dica: Mantenha o Run ligado e olhe seu True Tile branco.")
				.intermediateTip("Encadeie cliques nos tiles 'tick perfect' assim que o fogo sumir.")
				.advancedTip("Pule Coffins no Floor 1 para guardar tempo para os andares finais.")
				.build(),

			StaticRouteEntry.builder()
				.id("f2-active")
				.floorNumber(2)
				.variantName("Floor 2 — Sua Rota Ativa (62 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.INTERMEDIATE)
				.estimatedTileDistance(86)
				.requirements("62 Agility • Labels: 'wait here', 'wait 1t', 'sword', 'tick perfect'")
				.numberedWaypoints(List.of(
					"1. Pare em 'wait here' e observe o marcador 'sword' + o True Tile Vermelho da Knight Sword.",
					"2. Espere 1 tick no marcador 'wait 1t' antes de entrar no corredor seguinte.",
					"3. Use os tiles Amarelos 'tick perfect' para encadear até as escadas do Floor 3."
				))
				.obstacleExplanation("Quadrado Vermelho sólido é SEMPRE Bolt ou Knight Sword atacando.")
				.beginnerTip("Dica: Entre sempre logo atrás da Knight Sword assim que ela passar.")
				.intermediateTip("Use os guias Cinzas para manter o ritmo de 2 tiles por tick.")
				.advancedTip("Clique nos tiles 'tick perfect' no primeiro tick limpo.")
				.build(),

			StaticRouteEntry.builder()
				.id("f3-active")
				.floorNumber(3)
				.variantName("Floor 3 — Sua Rota Ativa (83 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.INTERMEDIATE)
				.estimatedTileDistance(118)
				.requirements("72 Agility • Verde = Seguro | Amarelo = Timing ('tick perfect') | Cinza = Guias 2-Tiles")
				.numberedWaypoints(List.of(
					"1. Siga os tiles Verdes e Amarelos pelo corredor de chamas ('tick perfect' marca o salto certo).",
					"2. Use os guias Cinzas de 2 em 2 para pular os Blue Teleporters sem erro.",
					"3. No corredor final, desvie dos Bolts Vermelhos avançando pelas fileiras Verdes/Amarelas até o Floor 4."
				))
				.obstacleExplanation("Os guias Cinzas alinham seus saltos de 2 tiles (Run ON) por cima dos obstáculos.")
				.beginnerTip("Dica: Foque primeiro nos quadrados Vermelhos (Bolts) no corredor final.")
				.intermediateTip("Acompanhe seu True Tile branco nas fileiras Verdes e Amarelas.")
				.advancedTip("Passar o corredor final direto economiza mais de 15 segundos.")
				.build(),

			StaticRouteEntry.builder()
				.id("f4-active")
				.floorNumber(4)
				.variantName("Floor 4 — Sua Rota Ativa (196 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.ADVANCED)
				.estimatedTileDistance(134)
				.requirements("82 Agility • Labels: 'fast', 'tick perfect', 'wait 1t if tick perfect', 'bank', 'FLOOR 5'")
				.numberedWaypoints(List.of(
					"1. Siga os tiles Verdes seguros e Amarelos ('fast' / 'tick perfect') nos corredores de espada e portais.",
					"2. Em 'wait 1t if tick perfect', segure 1 tick se chegou no ciclo perfeito para manter a sincronia.",
					"3. Siga os guias Cinzas até o marcador 'FLOOR 5' (ou 'bank' se for encerrar)."
				))
				.obstacleExplanation("Apenas Bolts e Knight Swords são Vermelhos sólidos — nunca confundem com o chão.")
				.beginnerTip("Dica: Se quiser menos coisas na tela, desmarque 'Show Custom Note Category' nas configurações.")
				.intermediateTip("Pule os Coffins do Floor 4 se tiver menos de 2:30 para o Floor 5.")
				.advancedTip("Use a linha 'fast' quando dominar o timing das espadas.")
				.build(),

			StaticRouteEntry.builder()
				.id("f5-active")
				.floorNumber(5)
				.variantName("Floor 5 — Sua Rota Ativa (136 Tiles)")
				.focus(RouteFocus.EDUCATIONAL)
				.tier(SkillTier.ADVANCED)
				.estimatedTileDistance(162)
				.requirements("92 Agility • Labels: 'rush', 'spam click', 'here', '8secs', '31secs'")
				.numberedWaypoints(List.of(
					"1. Arrancada no tile Amarelo 'rush' e alinhamento nos marcadores 'here'.",
					"2. Em 'spam click', clique rapidamente na transição de raios/teleporters.",
					"3. Atravesse o gauntlet final pelas linhas Verdes/Amarelas desviando dos Bolts Vermelhos até o Grand Hallowed Coffin (timings '8secs' / '31secs')."
				))
				.obstacleExplanation("Verde = Seguro, Amarelo = Ação/Timing, Cinza = Guias, Vermelho sólido = Bolts/Swords.")
				.beginnerTip("Dica: Pule os Coffins laterais até dominar a Fase 5 com calma.")
				.intermediateTip("Deixe a câmera bem reta no corredor final de bolts.")
				.advancedTip("Use os marcadores '8secs' e '31secs' para otimizar os Coffins finais.")
				.build()
		);
	}
}
