package app.A;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

import java.util.Map;
import java.util.Scanner;

/**
 * Denne del er kodet med AI, blot som visualisering
 * Starter en Javalin-server, så visualization.html kan hente A*-data fra Java.
 *
 * CONSOLECONTROLL = true  -> man trykker Y (+ Enter) i konsollen for næste step,
 *                            browseren viser bare hvad der sker.
 * CONSOLECONTROLL = false -> man styrer fra browseren med START og NEXT.
 *
 * Åbn http://localhost:7070 når serveren kører.
 */
public class AServer {

    public static final boolean CONSOLECONTROLL = false;

    private static final int PORT = 7070;

    record DestinationRequest(int row, int col) {}

    public static void main(String[] args) {
        // Standard-destination nederst til højre (kan ændres ved at klikke i browseren).
        // Bemærk: (7,5) fra A.main er en væg i gridet.
        AStepSearch search = new AStepSearch(7, 7);

        Javalin app = Javalin.create(config ->
                config.staticFiles.add("/public", Location.CLASSPATH)
        ).start(PORT);

        app.get("/", ctx -> ctx.redirect("/visualization.html"));

        // Hele tilstanden: grid, visited, frontier, sti osv.
        app.get("/api/state", ctx -> ctx.json(search.getState(CONSOLECONTROLL)));

        // Vælg ny destination (virker i begge tilstande) - nulstiller søgningen
        app.post("/api/destination", ctx -> {
            DestinationRequest req = ctx.bodyAsClass(DestinationRequest.class);
            if (!AStepSearch.isValidDestination(req.row(), req.col())) {
                ctx.status(400).json(Map.of("error", "Cellen kan ikke vælges som destination"));
                return;
            }
            search.reset(req.row(), req.col());
            if (CONSOLECONTROLL) {
                System.out.println("\nNy destination valgt i browseren: (" + req.row() + "," + req.col()
                        + "). Tryk Y for første step.");
            }
            ctx.json(search.getState(CONSOLECONTROLL));
        });

        // START: nulstil og tag første step
        app.post("/api/start", ctx -> {
            if (CONSOLECONTROLL) {
                ctx.status(403).json(Map.of("error", "CONSOLECONTROLL er slået til - brug Y i konsollen"));
                return;
            }
            int[] dest = search.getDestination();
            search.reset(dest[0], dest[1]);
            search.step();
            ctx.json(search.getState(CONSOLECONTROLL));
        });

        // NEXT: tag næste step
        app.post("/api/next", ctx -> {
            if (CONSOLECONTROLL) {
                ctx.status(403).json(Map.of("error", "CONSOLECONTROLL er slået til - brug Y i konsollen"));
                return;
            }
            search.step();
            ctx.json(search.getState(CONSOLECONTROLL));
        });

        System.out.println("Visualisering kører på http://localhost:" + PORT);

        if (CONSOLECONTROLL) {
            runConsole(search);
        } else {
            System.out.println("Styr søgningen fra browseren med START og NEXT.");
        }
    }

    private static void runConsole(AStepSearch search) {
        System.out.println("CONSOLECONTROLL er slået til.");
        System.out.println("Y = næste step, R = start forfra, Q = afslut (tryk Enter bagefter)");

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String input = scanner.nextLine().trim().toUpperCase();
            switch (input) {
                case "Y" -> {
                    if (search.isFinished()) {
                        System.out.println("Søgningen er færdig. Tryk R for at starte forfra eller vælg en ny destination i browseren.");
                    } else {
                        search.step();
                        System.out.println(search.describeLastStep());
                    }
                }
                case "R" -> {
                    int[] dest = search.getDestination();
                    search.reset(dest[0], dest[1]);
                    System.out.println("Søgningen er nulstillet. Tryk Y for første step.");
                }
                case "Q" -> {
                    System.out.println("Afslutter.");
                    System.exit(0);
                }
                default -> System.out.println("Ukendt input. Brug Y, R eller Q.");
            }
        }
    }
}
