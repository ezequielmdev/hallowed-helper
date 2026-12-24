package com.ck8.sepulchremaster.guide;

import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.i18n.PluginLanguage;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;

/**
 * Educational guide repository for all five Hallowed Sepulchre floors (Levels 52, 62, 72, 82, 92).
 * Provides localized PT-BR educational prose while strictly preserving official OSRS item,
 * skill, location, and obstacle names in English.
 */
@Singleton
public class FloorGuideRepository
{
	private final Map<SepulchreFloor, FloorGuideData> guides = new EnumMap<>(SepulchreFloor.class);
	private final Map<SepulchreFloor, FloorGuideData> guidesPtBr = new EnumMap<>(SepulchreFloor.class);

	public FloorGuideRepository()
	{
		initEnglishGuides();
		initPtBrGuides();
	}

	private void initEnglishGuides()
	{
		guides.put(SepulchreFloor.FLOOR_1, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_1)
			.levelRequirement(52)
			.summary("Introductory floor teaching Wizard Statue flame rhythms, Crossbowman bolts, and your first coffin skill checks.")
			.phaseWalkthrough(List.of(
				"Phase 1 — Opening Flame Corridor: Stand on your first reference tile and wait for the Wizard Statue flames to vanish. Click immediately onto the next marked tile (running moves 2 tiles per tick).",
				"Phase 2 — Crossbowman Hallway: Watch the red True-Tile boxes of incoming bolts. Step into a clear lane and run straight past the statues without zig-zagging.",
				"Phase 3 — Optional Side Coffin: Only detour if farming early Hallowed Marks (Bridge: 56 Con / Brazier: 54 Prayer / Portal: 7 Magic / Grapple: 62 Ranged).",
				"Phase 4 — Exit Stairs: Descend immediately to bank extra time for deeper floors."
			))
			.layoutVariants(List.of(
				"Northwest Entry (Standard straight flame corridor into bolt hallway)",
				"Northeast Entry (Corner turn into staggered statues, fast stairs access)",
				"Southwest Entry (Longer opening sprint, bridge coffin close to main lane)"
			))
			.obstacles(List.of(
				"Wizard Statues: Emit directional flames on a fixed cadence; step past immediately after flames dissipate.",
				"Crossbowman Statues: Fire bolts down straight lanes; sidestep into safe rows between shots.",
				"Broken Bridge / Brazier / Portal / Pillar: Optional side chambers guarding Floor 1 coffins."
			))
			.coffinLocations(List.of(
				"North Chamber Coffin: Behind Broken Bridge (56 Construction, 2 planks, 5 nails, hammer).",
				"East Chamber Coffin: Behind Unlit Brazier (54 Prayer, 2 vampyre dust).",
				"West Chamber Coffin: Behind Magical Portal (7 Magic + enchant spell) or Grapple Pillar (62 Ranged)."
			))
			.educationalStrategies(List.of(
				"Focus on learning true-tile movement: running moves 2 tiles per game tick.",
				"Skip Floor 1 coffins once you unlock Floor 3+ unless hunting early Hallowed Marks.",
				"Place manual reference markers at corridor entry tiles so you align cleanly before moving."
			))
			.recommendedGear(List.of(
				"Weight-reducing outfit (Graceful) to preserve run energy",
				"Hallowed Ring (optional, prevents damage from fails when learning)",
				"Basic coffin supplies if looting (Hammer, Planks/Nails, Vampyre Dust)"
			))
			.commonMistakes(List.of(
				"Clicking too late after a Wizard Statue flame finishes and clipping the next burst.",
				"Running diagonally across a bolt lane without checking which row the Crossbowman targets.",
				"Spending excessive time looting Floor 1 coffins when aiming for higher-floor completion."
			))
			.build());

		guides.put(SepulchreFloor.FLOOR_2, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_2)
			.levelRequirement(62)
			.summary("Introduces Knight Swords alongside overlapping Wizard Statues and longer Crossbow corridors.")
			.phaseWalkthrough(List.of(
				"Phase 1 — Entry Statues: Identify which wing (N/S/E/W) you spawned in and cross the opening Wizard Statues as soon as the flames disappear.",
				"Phase 2 — Knight Sword Corridor: Watch the red True-Tile of the patrolling sword. Step into the lane right behind the sword as it passes and duck into the safe alcove.",
				"Phase 3 — Crossbow Gallery: Align your camera along the hallway, dodge red bolt True-Tiles early, and chain clicks through the safe row.",
				"Phase 4 — Central Stairs: Reach the stairs with 1:20+ banked to stay comfortable on Floor 3."
			))
			.layoutVariants(List.of(
				"North Wing (Quick flame pair into sword lane)",
				"South Wing (Extended crossbow gallery before central stairs)",
				"East Wing (Compact coffin detour near the mid-section)",
				"West Wing (Double flame corridor followed by sword patrol)"
			))
			.obstacles(List.of(
				"Knight Swords: Glide along corridors and knock you back if you occupy their path.",
				"Paired Wizard Statues: Alternate flame bursts across narrow walkways.",
				"Crossbowman Galleries: Require clean horizontal dodging while advancing forward."
			))
			.coffinLocations(List.of(
				"Side Alcove Coffins (2 per run): Guarded by Brazier (54 Prayer), Bridge (56 Construction), or Grapple (62 Ranged)."
			))
			.educationalStrategies(List.of(
				"Walk or run behind a Knight Sword as soon as it passes your lane; never try to race it head-on.",
				"Treat every sword lane as a two-step rhythm: enter behind the blade, exit into the alcove.",
				"Hallowed Focus and Hallowed Symbol speed up Floor 2 coffin obstacles if you are farming marks."
			))
			.recommendedGear(List.of(
				"Full Graceful + Stamina potion (1 dose per 1-2 runs at lower Agility)",
				"Hallowed Symbol & Hallowed Hammer if looting Floor 2 coffins",
				"Lockpick or Strange Old Lockpick for faster coffin opening"
			))
			.commonMistakes(List.of(
				"Underestimating the Knight Sword hitbox when turning corners.",
				"Stopping on an odd tile between two Wizard Statues instead of reaching the safe pocket.",
				"Forgetting to re-enable Run after walking a tight obstacle."
			))
			.build());

		guides.put(SepulchreFloor.FLOOR_3, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_3)
			.levelRequirement(72)
			.summary("Introduces Teleporter Tiles (yellow speed pads and blue setback pads) combined with flames and bolts.")
			.phaseWalkthrough(List.of(
				"Phase 1 — Flame Corridor Sequence (Color-Coded 1→5): Follow the 2-wide color tiles: 1 (Green) → 2 (Cyan) → 3 (Yellow) → 4 (Magenta) → 5 (Orange). Move on the exact tick flames vanish so you never lose rhythm.",
				"Phase 2 — Teleporter Lane: Yellow pads boost you forward; Blue pads send you back. Keep Run ON and use your cyan Player True-Tile to jump cleanly over single blue tiles (2 tiles per tick).",
				"Phase 3 — Mid Safe Pocket & Optional Coffin: Pause 1 beat to align your camera straight down the final gauntlet. Skip the coffin while learning.",
				"Phase 4 — Final Bolt + Flame Gauntlet (Seq 1→4): Dodge red bolt True-Tiles first, advancing line by line (Green → Cyan → Yellow → Magenta) between flame bursts straight to Floor 4 stairs."
			))
			.layoutVariants(List.of(
				"East Corridor (Signature long teleporter + crossbow gauntlet at the end)",
				"West Corridor (Flame alcove sequence leading into dual-lane teleporter sprint)"
			))
			.obstacles(List.of(
				"Blue Teleporter Tiles: Teleport you backward on contact, costing significant time.",
				"Yellow Teleporter Tiles: Boost you forward across hazards when stepped on cleanly.",
				"Final Gauntlet: Combines Crossbowman bolts with synchronized Wizard Statue flames."
			))
			.coffinLocations(List.of(
				"Mid-floor Grapple / Portal Coffin: High mark yield; recommended once comfortable with Floor 3 timing.",
				"Pre-stairs Coffin: Accessible via Bridge or Brazier before descending to Floor 4."
			))
			.educationalStrategies(List.of(
				"Learn the two-tile run jump: running lets you skip over a single blue teleporter tile cleanly.",
				"In the final Floor 3 gauntlet, prioritize dodging bolts first—flames follow a predictable cycle.",
				"Use manual reference tiles on safe pause pockets midway through the long corridor."
			))
			.recommendedGear(List.of(
				"Hallowed Ring strongly recommended while learning Floor 3",
				"Hallowed Grapple (eliminates grapple failures on Floor 3 coffins)",
				"Strange Old Lockpick for rapid coffin looting"
			))
			.commonMistakes(List.of(
				"Landing on a blue teleporter tile because of an odd-distance run click.",
				"Panicking during the final flame-and-bolt corridor and backtracking into a second bolt.",
				"Running out of run energy before the final sprint."
			))
			.build());

		guides.put(SepulchreFloor.FLOOR_4, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_4)
			.levelRequirement(82)
			.summary("High-precision floor combining Knight Swords, Lightning-style bursts, Teleporter Tiles, and tight flame windows.")
			.phaseWalkthrough(List.of(
				"Phase 1 — Sword + Teleporter Weave: Enter behind the Knight Sword's red True-Tile and hop over blue pads into side safe pockets.",
				"Phase 2 — Double Wizard Statues: Statues fire in alternating sets. Wait on your marked tile until the front flame clears, then sprint straight through to the next safe pocket.",
				"Phase 3 — Crossbow + Portal Corridor: Prioritize avoiding red bolt lanes; use yellow pads only when your landing tile is clear.",
				"Phase 4 — Floor 4 Coffins & Exit: Loot Floor 4 coffins only if you have >2:30 remaining for Floor 5."
			))
			.layoutVariants(List.of(
				"North Path (Long sword + teleporter corridor into double flame chamber)",
				"South Path (Crossbow + teleporter weave into synchronized statue corridor)"
			))
			.obstacles(List.of(
				"Sword + Teleporter Combo: Requires stepping into safe pockets while avoiding blue pads.",
				"Synchronized Double Wizard Statues: Narrow timing windows across consecutive safe tiles.",
				"High-speed Crossbow Lanes: Multiple statues firing staggered patterns."
			))
			.coffinLocations(List.of(
				"Floor 4 Coffins (2 available): Excellent Hallowed Marks and high-tier supply drops; worth looting on Floor 4-5 runs."
			))
			.educationalStrategies(List.of(
				"Break Floor 4 into short mental checkpoints rather than clicking far down the corridor.",
				"Step into safe pockets during sword passes, then sprint immediately as the blade clears.",
				"If learning Floor 5, skip Floor 4 coffins initially to maximize remaining timer for Floor 5."
			))
			.recommendedGear(List.of(
				"Hallowed Ring, Hallowed Grapple, Hallowed Focus, Hallowed Symbol, Hallowed Hammer",
				"Strange Old Lockpick (saves several seconds per coffin)",
				"1-2 Stamina potions and light food or Saradomin brews while learning"
			))
			.commonMistakes(List.of(
				"Over-clicking through a teleporter + sword section and losing track of your true tile.",
				"Greedy coffin looting when less than 2:30 remains for Floor 5.",
				"Failing to pause one beat to align with the flame corridor rhythm."
			))
			.build());

		guides.put(SepulchreFloor.FLOOR_5, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_5)
			.levelRequirement(92)
			.summary("The Grand Vault: five intense obstacle gauntlets culminating at the Grand Hallowed Coffin (Ring of Endurance).")
			.phaseWalkthrough(List.of(
				"Phase 1 — Lightning & Sword Entry: Step past the lightning zone immediately after it strikes, then trail directly behind the Knight Sword's red True-Tile.",
				"Phase 2 — Flame & Bolt Hall: Align camera straight down the hall; advance on flame clear while sidestepping red bolt True-Tiles.",
				"Phase 3 — Teleporter & Lightning Sprint: Use yellow speed pads to cross long stretches and avoid blue setback pads using 2-tile run steps.",
				"Phase 4 — Triple-Hazard Corridor (Optional 3 Side Coffins): Take controlled short clicks between safe pockets. Loot side coffins only if >1:15 remains for Phase 5.",
				"Phase 5 — Final 5-Row Gauntlet → Grand Hallowed Coffin: Follow yellow safe rows and avoid red danger tiles. Clear each bolt wave calmly and open the Grand Coffin for Ring of Endurance rolls."
			))
			.layoutVariants(List.of(
				"Single Fixed Gauntlet (5 sequential stages: Lightning/Sword, Arrow/Flame, Teleporter Sprint, Triple-Hazard Hall, Final 5-Row Gauntlet)"
			))
			.obstacles(List.of(
				"Lightning Traps: Strike marked floor zones periodically; move through immediately after the discharge.",
				"Final 5-Row Crossbow + Flame + Teleporter Hall: The signature test of movement precision.",
				"Grand Hallowed Coffin: Grants 1/200 chance at Ring of Endurance plus substantial Agility XP."
			))
			.coffinLocations(List.of(
				"Three Optional Side Coffins along Floor 5 (best mark/loot rate in the Sepulchre).",
				"Grand Hallowed Coffin at the end of the final gauntlet (no skill-check obstacle required)."
			))
			.educationalStrategies(List.of(
				"Master each of the 5 Floor 5 stages individually; use the Mistake Analyzer after each run to pinpoint which stage costs the most time.",
				"In the final corridor, keep your camera aligned straight down the lane so bolt rows are unmistakable.",
				"Use Hallowed Tokens only if you need extra practice time on the final gauntlet."
			))
			.recommendedGear(List.of(
				"Complete Hallowed Toolset (Ring, Grapple, Focus, Symbol, Hammer)",
				"Strange Old Lockpick + Graceful + Stamina potions",
				"Vampyre Dust, 2 Planks, Nails, Enchant Runes if looting Floor 5 side coffins"
			))
			.commonMistakes(List.of(
				"Rushing the final lightning + bolt lane without waiting for a clean opening.",
				"Camera angled diagonally in the final hallway, causing misclicks onto adjacent bolt rows.",
				"Looting all side coffins while still learning the final gauntlet and running out of time."
			))
			.build());
	}

	private void initPtBrGuides()
	{
		guidesPtBr.put(SepulchreFloor.FLOOR_1, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_1)
			.levelRequirement(52)
			.summary("Andar introdutório para aprender o ritmo das chamas das Wizard Statues, os disparos das Crossbowman Statues e os primeiros desafios de Coffin.")
			.phaseWalkthrough(List.of(
				"Fase 1 — Corredor de Fogo Inicial: Pare no primeiro tile de referência e aguarde as chamas da Wizard Statue apagarem. Clique imediatamente no próximo tile marcado (com Run ligado você anda 2 tiles por tick).",
				"Fase 2 — Corredor de Crossbowman: Observe os quadrados vermelhos de True Tile dos bolts vindo na sua direção. Entre em uma fileira livre e corra reto sem zigue-zague.",
				"Fase 3 — Coffin Lateral Opcional: Só faça o desvio se estiver farmando Hallowed Marks iniciais (Broken Bridge: 56 Construction / Unlit Brazier: 54 Prayer / Magical Portal: 7 Magic / Grapple Pillar: 62 Ranged).",
				"Fase 4 — Escadas de Saída: Desça imediatamente para acumular tempo extra para os andares mais profundos."
			))
			.layoutVariants(List.of(
				"Entrada Noroeste (Corredor reto de chamas seguido pelo corredor de bolts)",
				"Entrada Nordeste (Curva fechada com estátuas alternadas e acesso rápido às escadas)",
				"Entrada Sudoeste (Corrida inicial mais longa, Coffin da Broken Bridge perto da rota principal)"
			))
			.obstacles(List.of(
				"Wizard Statues: Disparam chamas direcionais em ritmo fixo; passe imediatamente após o fogo apagar.",
				"Crossbowman Statues: Disparam bolts em linha reta; desvie para fileiras livres entre os disparos.",
				"Broken Bridge / Unlit Brazier / Magical Portal / Grapple Pillar: Salas laterais opcionais que guardam os Coffins do Floor 1."
			))
			.coffinLocations(List.of(
				"Coffin da Sala Norte: Atrás da Broken Bridge (56 Construction, 2 Planks, 5 Nails, Hammer).",
				"Coffin da Sala Leste: Atrás do Unlit Brazier (54 Prayer, 2 Vampyre Dust).",
				"Coffin da Sala Oeste: Atrás do Magical Portal (7 Magic + magia Enchant) ou Grapple Pillar (62 Ranged)."
			))
			.educationalStrategies(List.of(
				"Foque em dominar a movimentação pelo True Tile: correndo você avança 2 tiles por tick.",
				"Pule os Coffins do Floor 1 assim que liberar o Floor 3+, a menos que esteja buscando Hallowed Marks iniciais.",
				"Use marcadores manuais na entrada dos corredores para alinhar o personagem antes de correr."
			))
			.recommendedGear(List.of(
				"Conjunto Graceful para preservar energia de Run",
				"Hallowed Ring (opcional, evita dano e stun ao falhar obstáculos enquanto aprende)",
				"Suprimentos básicos de Coffin se for abrir baús (Hammer, Planks/Nails, Vampyre Dust)"
			))
			.commonMistakes(List.of(
				"Clicar tarde demais depois que o fogo da Wizard Statue apaga e levar o próximo disparo.",
				"Correr na diagonal em um corredor de bolts sem olhar qual fileira a Crossbowman Statue está mirando.",
				"Gastar tempo demais abrindo Coffins no Floor 1 quando o objetivo é completar andares mais altos."
			))
			.build());

		guidesPtBr.put(SepulchreFloor.FLOOR_2, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_2)
			.levelRequirement(62)
			.summary("Introduz as Knight Swords junto com Wizard Statues intercaladas e corredores mais longos de Crossbowman.")
			.phaseWalkthrough(List.of(
				"Fase 1 — Estátuas de Entrada: Identifique em qual ala (N/S/L/O) você nasceu e atravesse as Wizard Statues iniciais assim que o fogo apagar.",
				"Fase 2 — Corredor da Knight Sword: Acompanhe o True Tile vermelho da espada. Entre no corredor logo atrás da lâmina assim que ela passar e entre no recuo seguro.",
				"Fase 3 — Galeria de Crossbowman: Alinhe a câmera reto pelo corredor, desvie cedo dos True Tiles vermelhos dos bolts e encadeie os cliques na fileira livre.",
				"Fase 4 — Escadas Centrais: Chegue às escadas com 1:20+ acumulados para ficar tranquilo no Floor 3."
			))
			.layoutVariants(List.of(
				"Ala Norte (Par rápido de chamas seguido de corredor de Knight Sword)",
				"Ala Sul (Galeria longa de bolts antes das escadas centrais)",
				"Ala Leste (Desvio curto de Coffin perto do meio do andar)",
				"Ala Oeste (Corredor duplo de chamas seguido de patrulha de Knight Sword)"
			))
			.obstacles(List.of(
				"Knight Swords: Deslizam pelos corredores e empurram você para trás se encostar na trajetória.",
				"Wizard Statues em Par: Alternam rajadas de fogo em passarelas estreitas.",
				"Galerias de Crossbowman: Exigem desvios laterais limpos enquanto avança."
			))
			.coffinLocations(List.of(
				"Coffins Laterais (2 por run): Protegidos por Unlit Brazier (54 Prayer), Broken Bridge (56 Construction) ou Grapple Pillar (62 Ranged)."
			))
			.educationalStrategies(List.of(
				"Entre sempre atrás da Knight Sword assim que ela passar; nunca tente correr de frente contra ela.",
				"Trate o corredor da espada em dois tempos: entre atrás da lâmina e saia direto para o recuo seguro.",
				"Hallowed Focus e Hallowed Symbol aceleram os Coffins do Floor 2 se você estiver farmando Hallowed Marks."
			))
			.recommendedGear(List.of(
				"Graceful completo + Stamina Potion (1 dose a cada 1-2 runs em níveis menores de Agility)",
				"Hallowed Symbol e Hallowed Hammer se estiver abrindo Coffins do Floor 2",
				"Lockpick ou Strange Old Lockpick para abrir Coffins mais rápido"
			))
			.commonMistakes(List.of(
				"Subestimar o alcance do True Tile da Knight Sword ao fazer curvas.",
				"Parar em um tile ímpar entre duas Wizard Statues em vez de chegar no recuo seguro.",
				"Esquecer de religar o Run depois de andar em algum obstáculo apertado."
			))
			.build());

		guidesPtBr.put(SepulchreFloor.FLOOR_3, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_3)
			.levelRequirement(72)
			.summary("Introduz os Teleporter Tiles (amarelos de impulso e azuis de recuo) combinados com chamas e bolts.")
			.phaseWalkthrough(List.of(
				"Fase 1 — Sequência do Corredor de Fogo (2 Cores: 1→5): Siga os tiles alternados em 2 cores: 1 (Verde) → 2 (Azul) → 3 (Verde) → 4 (Azul) → 5 (Verde). Clique no exato tick em que o fogo à frente apagar para manter o ritmo.",
				"Fase 2 — Corredor de Teleporters: Pads amarelos impulsionam para frente; pads azuis jogam você para trás. Mantenha o Run ligado e use seu True Tile ciano para pular tiles azuis isolados (2 tiles por tick).",
				"Fase 3 — Pausa Intermediária e Coffin Opcional: Respire 1 tick para alinhar a câmera reto no corredor final. Pule o Coffin enquanto estiver aprendendo.",
				"Fase 4 — Corredor Final de Bolts + Fogo (Seq 1→4): Desvie primeiro dos True Tiles vermelhos dos bolts, avançando linha por linha (1 Verde → 2 Azul → 3 Verde → 4 Azul) entre as chamas até as escadas do Floor 4."
			))
			.layoutVariants(List.of(
				"Corredor Leste (Corredor clássico de fogo 1→5 + teleporters + gauntlet final)",
				"Corredor Oeste (Sequência de recuos de fogo levando ao sprint de teleporters em duas faixas)"
			))
			.obstacles(List.of(
				"Blue Teleporter Tiles: Teleportam você para trás ao pisar, custando tempo precioso.",
				"Yellow Teleporter Tiles: Impulsionam para frente pulando obstáculos quando usados corretamente.",
				"Gauntlet Final: Combina bolts de Crossbowman com chamas sincronizadas de Wizard Statues."
			))
			.coffinLocations(List.of(
				"Coffin de Grapple / Portal no meio do andar: Ótimo rendimento de Hallowed Marks quando já domina o Floor 3.",
				"Coffin Pré-escadas: Acessível via Broken Bridge ou Unlit Brazier antes de descer para o Floor 4."
			))
			.educationalStrategies(List.of(
				"Domine o salto de 2 tiles: correndo você pula exatamente por cima de um Blue Teleporter Tile sem ativá-lo.",
				"No gauntlet final do Floor 3, priorize desviar dos bolts primeiro — as chamas seguem um ritmo previsível.",
				"Use os tiles coloridos numerados (1→5) para nunca confundir qual parada é a próxima."
			))
			.recommendedGear(List.of(
				"Hallowed Ring altamente recomendado enquanto aprende o Floor 3",
				"Hallowed Grapple (elimina falhas no Grapple Pillar dos Coffins do Floor 3)",
				"Strange Old Lockpick para abrir Coffins rapidamente"
			))
			.commonMistakes(List.of(
				"Pisar em um Blue Teleporter Tile por clicar a uma distância ímpar.",
				"Entrar em pânico no corredor final de fogo e bolts e voltar para trás tomando um segundo bolt.",
				"Ficar sem energia de Run antes do sprint final."
			))
			.build());

		guidesPtBr.put(SepulchreFloor.FLOOR_4, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_4)
			.levelRequirement(82)
			.summary("Andar de alta precisão combinando Knight Swords, Teleporter Tiles e janelas apertadas de Wizard Statues duplas.")
			.phaseWalkthrough(List.of(
				"Fase 1 — Espada + Teleporters: Entre logo atrás do True Tile vermelho da Knight Sword e salte sobre os pads azuis até os recuos laterais.",
				"Fase 2 — Wizard Statues Duplas: As estátuas disparam em grupos alternados. Espere no tile marcado até o fogo da frente apagar e corra reto para o próximo recuo.",
				"Fase 3 — Corredor de Bolts + Portais: Priorize desviar das fileiras dos bolts vermelhos; use pads amarelos apenas quando o tile de destino estiver livre.",
				"Fase 4 — Coffins do Floor 4 e Saída: Só abra os Coffins do Floor 4 se tiver mais de 2:30 sobrando para o Floor 5."
			))
			.layoutVariants(List.of(
				"Rota Norte (Corredor longo de espada + teleporters seguido de câmara dupla de chamas)",
				"Rota Sul (Zigue-zague de bolts + teleporters até o corredor sincronizado de estátuas)"
			))
			.obstacles(List.of(
				"Combo Espada + Teleporter: Exige entrar nos recuos seguros desviando dos pads azuis.",
				"Wizard Statues Duplas Sincronizadas: Janelas curtas entre tiles seguros consecutivos.",
				"Corredores Rápidos de Crossbowman: Múltiplas estátuas disparando em padrões intercalados."
			))
			.coffinLocations(List.of(
				"Coffins do Floor 4 (2 disponíveis): Excelente fonte de Hallowed Marks e suprimentos; valem muito a pena em runs completas de F4-F5."
			))
			.educationalStrategies(List.of(
				"Divida o Floor 4 em checkpoints mentais curtos em vez de clicar lá no fundo do corredor.",
				"Entre nos recuos durante a passagem da espada e arranque imediatamente assim que a lâmina liberar.",
				"Enquanto aprende o Floor 5, pule os Coffins do Floor 4 para chegar com o máximo de tempo restante."
			))
			.recommendedGear(List.of(
				"Hallowed Ring, Hallowed Grapple, Hallowed Focus, Hallowed Symbol, Hallowed Hammer",
				"Strange Old Lockpick (economiza vários segundos por Coffin)",
				"1-2 Stamina Potions e comida leve ou Saradomin Brew enquanto aprende"
			))
			.commonMistakes(List.of(
				"Clicar longe demais no trecho de teleporter + espada e perder a referência do True Tile.",
				"Abrir Coffins com menos de 2:30 no relógio para o Floor 5.",
				"Não esperar 1 batida para sincronizar com o ritmo das Wizard Statues."
			))
			.build());

		guidesPtBr.put(SepulchreFloor.FLOOR_5, FloorGuideData.builder()
			.floor(SepulchreFloor.FLOOR_5)
			.levelRequirement(92)
			.summary("O Grand Vault: cinco fases intensas culminando no Grand Hallowed Coffin (chance de Ring of Endurance).")
			.phaseWalkthrough(List.of(
				"Fase 1 — Entrada de Raios e Espada: Avance imediatamente após o raio atingir o chão e siga logo atrás do True Tile vermelho da Knight Sword.",
				"Fase 2 — Corredor de Fogo e Bolts: Alinhe a câmera reto pelo corredor; avance quando as chamas apagarem desviando dos True Tiles vermelhos dos bolts.",
				"Fase 3 — Sprint de Teleporters e Raios: Use pads amarelos para atravessar trechos longos e pule os pads azuis mantendo o Run ligado.",
				"Fase 4 — Corredor Triplo (3 Coffins Laterais Opcionais): Faça cliques curtos e controlados entre os pontos seguros. Só abra os Coffins laterais se tiver mais de 1:15 para a Fase 5.",
				"Fase 5 — Gauntlet Final de 5 Fileiras → Grand Hallowed Coffin: Siga as linhas amarelas seguras e evite os tiles vermelhos de perigo. Passe cada onda de bolts com calma e abra o Grand Hallowed Coffin para tentar o Ring of Endurance."
			))
			.layoutVariants(List.of(
				"Gauntlet Único Fixo (5 fases sequenciais: Raios/Espada, Bolts/Fogo, Sprint de Teleporters, Corredor Triplo, Gauntlet Final de 5 Fileiras)"
			))
			.obstacles(List.of(
				"Lightning Traps: Atingem áreas marcadas no chão periodicamente; atravesse logo após a descarga.",
				"Corredor Final de 5 Fileiras (Bolts + Fogo + Teleporters): O teste definitivo de precisão de True Tile.",
				"Grand Hallowed Coffin: Concede chance de 1/200 de Ring of Endurance além de alta XP de Agility."
			))
			.coffinLocations(List.of(
				"Três Coffins Laterais opcionais ao longo do Floor 5 (melhor taxa de Hallowed Marks e loot do minigame).",
				"Grand Hallowed Coffin no final da Fase 5 (não exige teste de skill extra)."
			))
			.educationalStrategies(List.of(
				"Domine cada uma das 5 fases individualmente; use a aba Stats (Analisador de Erros) após cada run para ver qual fase consome mais tempo.",
				"No corredor final, deixe a câmera alinhada bem reta para enxergar sem erro as fileiras dos bolts.",
				"Use Hallowed Tokens apenas se precisar de tempo extra para treinar a Fase 5."
			))
			.recommendedGear(List.of(
				"Kit completo Hallowed (Hallowed Ring, Hallowed Grapple, Hallowed Focus, Hallowed Symbol, Hallowed Hammer)",
				"Strange Old Lockpick + Graceful + Stamina Potions",
				"Vampyre Dust, 2 Planks, Nails e Runes de Enchant se for abrir os Coffins laterais do Floor 5"
			))
			.commonMistakes(List.of(
				"Acelerar no corredor final de raios e bolts sem esperar uma abertura limpa.",
				"Deixar a câmera torta na diagonal no corredor final, causando cliques na fileira errada.",
				"Abrir todos os Coffins laterais enquanto ainda está aprendendo a Fase 5 e ficar sem tempo."
			))
			.build());
	}

	public FloorGuideData getGuide(SepulchreFloor floor)
	{
		return getGuide(floor, PluginLanguage.EN);
	}

	public FloorGuideData getGuide(SepulchreFloor floor, PluginLanguage lang)
	{
		Map<SepulchreFloor, FloorGuideData> source = (lang == PluginLanguage.PT_BR) ? guidesPtBr : guides;
		if (floor == null || floor == SepulchreFloor.LOBBY)
		{
			return source.get(SepulchreFloor.FLOOR_1);
		}
		return source.getOrDefault(floor, source.get(SepulchreFloor.FLOOR_1));
	}
}
