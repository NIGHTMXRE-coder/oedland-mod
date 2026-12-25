# Glutland

Verwandelt die Oberwelt von Minecraft 1.20.1 (Forge 47) in ein Ödland:
trockene Erde statt Gras, ausgetrocknete Meere, tote Bäume, Ruinen, alte Straßen, keine Dörfer, keine Phantome oder Plünderer-Patrouillen, ab und zu ein Staubsturm.

Braucht **Fallout Wastelands**, **Mars's Fallout Expansion** und **Fallout Inspired Power Armor** (dazu GeckoLib und TaCZ).
Glutland holt sie in die normale Welt und verbindet ihre Gegner und Beute.

Wird zusätzlich eingebunden, wenn installiert:
- **Fallout Additions**: Kleidung in den Truhen, Möbel und Spielhallen in den Ruinen, Supermutanten und Nightstalker.
- **TaCZ Fallout Gunpack**: seine Waffen liegen in den Truhen.
- **Ambient Sounds**: ohne Vogelstimmen.

Rucksack aus **Sophisticated Backpacks** auf den Rücken: **Curios API** dazu installieren, dann gibt es im
Inventar einen eigenen Rücken-Platz.

Gegner sind selten, auch nachts. Raider halten sich vor allem in Städten (**The Lost Cities**, wenn installiert)
und in Raiderlagern auf. Der Tag dauert doppelt so lange wie sonst.

Staubsturm zum Ansehen: `/time set 30000`

**Shader:** Complementary zeigt den Sturm von selbst. Bliss hat seinen Sandsturm nur in Wüsten; damit er
überall kommt, in der Bliss-Zip `shaders/shaders.properties` öffnen und in der Zeile
`uniform.float.sandStorm` den Teil `if(in(biome, 5, 26, 27, 28), thunderStrength, 0)` durch `thunderStrength` ersetzen. In der Zeile
`uniform.float.noPuddleAreas` alles nach dem `=` durch `smooth(0, 15,15)` ersetzen, sonst entstehen Pfützen.

**Power-Rüstung:** braucht den Fusionskern im Inventar. Teile lassen sich auch von Hand anziehen;
aussteigen mit **N**.

Beim ersten Start ist die Minecraft-Musik aus und **R** lädt keine Shader mehr neu.

Änderungen an der Landschaft zeigen sich nur in neu erzeugten Welten.

Die fertige Jar liegt nach jedem Push unter **Actions → build → Artifacts**.
