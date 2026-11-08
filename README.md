# Dijkstra og A*

Projektet indeholder to algoritmer til at finde den korteste vej i et grid: **Dijkstra** og **A\***.
A\* bruger Manhattan-afstand som heuristik.

## Mit eget arbejde (uden AI)

Selve algoritmen har jeg skrevet selv uden brug af AI:

| Fil | Indhold |
|---|---|
| [`A.java`](src/main/java/app/A/A.java) | A\*-algoritmen: grid, heuristik, prioritetskø og rekonstruktion af stien |
| [`ANode.java`](src/main/java/app/A/ANode.java) | En node i gridet med række, kolonne og naboer |

## Visualisering (lavet med AI)

Da algoritmen var færdig, brugte jeg AI til at lave visualiseringen og muligheden for at gå frem ét step ad gangen fra konsollen.
Det var tilladt ifølge opgavesættet.
Koden ligger i separate klasser, så man tydeligt kan se forskel på mit eget arbejde og det AI-genererede:

| Fil | Indhold |
|---|---|
| [`AStepSearch.java`](src/main/java/app/A/AStepSearch.java) | Kører A\* ét step ad gangen og bruger `A` og `ANode` |
| [`AServer.java`](src/main/java/app/A/AServer.java) | Javalin-server, der sender data til browseren, og konsolstyring med `Y` |
| [`visualization.html`](src/main/resources/public/visualization.html) | Selve visualiseringen i browseren |

For at `AStepSearch` kunne genbruge min kode, er `private` fjernet fra nogle få felter og metoder i `A.java` (`grid`, `rows`, `cols`, `heuristic` og `NodeWithDist`).
Selve logikken i `A` og `ANode` er ikke ændret.

![Visualisering af A*](visual.png)

### Punkt og valg

| Punkt            | Betydning |
|------------------|---|
| **Start**        | Punktet søgningen starter fra |
| **Destination**  | Målet (klik på en celle for at vælge et nyt) |
| **Afsøgt**       | Celler der ligger i køen og venter på at blive besøgt |
| **Visited**      | Celler algoritmen har besøgt |
| **Nuværende**    | Cellen algoritmen står på lige nu |
| **Korteste vej** | Den korteste vej, når destinationen er fundet |
| **Væg**          | Blokerede celler |

Hver celle viser sit cellenummer `(række,kolonne)`. Celler som A\* har set, viser også `g` (afstand fra start), `h` (heuristik) og `f = g + h`.

## Sådan kører du det

1. Kør `main` i `AServer`.
2. Åbn [http://localhost:7070](http://localhost:7070) i browseren.
3. Vælg hvordan søgningen styres med variablen `CONSOLECONTROLL` i `AServer`:
   - `true`: skriv `Y` og tryk Enter i konsollen for at gå et step videre (`R` starter forfra, `Q` afslutter).
   - `false`: tryk **START** i browseren for første step og derefter **NEXT** for hvert nyt step.
