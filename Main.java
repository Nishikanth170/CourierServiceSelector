import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final int PORT = 8080;
    private static final QuoteService quoteService = new QuoteService();

    public static void main(String[] args) {
        startWebServer();
        runConsoleMenu();
    }

    private static void startWebServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

            // Serve index.html
            server.createContext("/", exchange -> {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
                    return;
                }
                Path htmlPath = Paths.get("index.html");
                if (Files.exists(htmlPath)) {
                    byte[] bytes = Files.readAllBytes(htmlPath);
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } else {
                    String fallback = "<h2>index.html not found</h2>"
                        + "<p>Ensure <code>index.html</code> is in the same folder where you run <code>java Main</code>.</p>";
                    sendResponse(exchange, 404, "text/html; charset=UTF-8", fallback);
                }
            });

            // Single Service Quote Endpoint: /api/quote?service=...&weight=...&zone=...&customer=...
            server.createContext("/api/quote", exchange -> {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
                try {
                    String service = params.get("service");
                    String customer = params.get("customer");
                    double weight = parseWeight(params.get("weight"));
                    Zone zone = Zone.fromString(params.get("zone"));

                    Shipment shipment = quoteService.createShipment(service, weight, zone, customer);
                    String json = "{\"ok\":true,\"quote\":" + shipmentToJson(shipment) + "}";
                    sendResponse(exchange, 200, "application/json; charset=UTF-8", json);
                } catch (InvalidInputException e) {
                    String json = "{\"ok\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}";
                    sendResponse(exchange, 400, "application/json; charset=UTF-8", json);
                }
            });

            // Compare All Services Endpoint: /api/compare?weight=...&zone=...&customer=...
            server.createContext("/api/compare", exchange -> {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
                try {
                    String customer = params.get("customer");
                    double weight = parseWeight(params.get("weight"));
                    Zone zone = Zone.fromString(params.get("zone"));

                    List<Shipment> quotes = quoteService.compareAll(weight, zone, customer);
                    List<String> notes = quoteService.getIneligibleNotes(weight, zone);

                    StringBuilder quotesJson = new StringBuilder("[");
                    for (int i = 0; i < quotes.size(); i++) {
                        if (i > 0) quotesJson.append(",");
                        quotesJson.append(shipmentToJson(quotes.get(i)));
                    }
                    quotesJson.append("]");

                    StringBuilder notesJson = new StringBuilder("[");
                    for (int i = 0; i < notes.size(); i++) {
                        if (i > 0) notesJson.append(",");
                        notesJson.append("\"").append(escapeJson(notes.get(i))).append("\"");
                    }
                    notesJson.append("]");

                    String json = "{\"ok\":true,\"quotes\":" + quotesJson + ",\"notes\":" + notesJson + "}";
                    sendResponse(exchange, 200, "application/json; charset=UTF-8", json);
                } catch (InvalidInputException e) {
                    String json = "{\"ok\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}";
                    sendResponse(exchange, 400, "application/json; charset=UTF-8", json);
                }
            });

            server.setExecutor(null);
            server.start();
            System.out.println("============================================================");
            System.out.println("  Courier Service Type Selector — Web UI Ready!");
            System.out.println("  Open in your browser: http://localhost:" + PORT);
            System.out.println("============================================================");
        } catch (IOException e) {
            System.out.println("[Notice] Could not start web server on port " + PORT + ": " + e.getMessage());
            System.out.println("Continuing in Console Menu mode...");
        }
    }

    private static void runConsoleMenu() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- COURIER SERVICE TYPE SELECTOR (CONSOLE FALLBACK) ---");
            System.out.println("1. Get Quote for a Specific Service");
            System.out.println("2. Compare All Available Services");
            System.out.println("3. Exit");
            System.out.print("Enter your choice (1-3): ");

            String choice = scanner.nextLine().trim();
            if ("3".equals(choice)) {
                System.out.println("Exiting Courier Service Type Selector. Goodbye!");
                System.exit(0);
            }

            if (!"1".equals(choice) && !"2".equals(choice)) {
                System.out.println("Invalid option. Please enter 1, 2, or 3.");
                continue;
            }

            try {
                System.out.print("Customer Name (press Enter for Walk-in): ");
                String customer = scanner.nextLine();

                System.out.print("Parcel Weight in kg (e.g., 2.5): ");
                double weight = parseWeight(scanner.nextLine());

                System.out.print("Destination Zone (LOCAL / REGIONAL / NATIONAL): ");
                Zone zone = Zone.fromString(scanner.nextLine());

                if ("1".equals(choice)) {
                    System.out.print("Service Type (STANDARD / EXPRESS / SAMEDAY): ");
                    String service = scanner.nextLine();
                    Shipment s = quoteService.createShipment(service, weight, zone, customer);
                    printShipmentDetails(s);
                } else {
                    List<Shipment> list = quoteService.compareAll(weight, zone, customer);
                    System.out.println("\n=== Side-by-Side Service Comparison ===");
                    for (Shipment s : list) {
                        printShipmentDetails(s);
                    }
                    for (String note : quoteService.getIneligibleNotes(weight, zone)) {
                        System.out.println("* Note: " + note);
                    }
                }
            } catch (InvalidInputException e) {
                System.out.println("\n[Validation Error] " + e.getMessage());
            }
        }
    }

    private static void printShipmentDetails(Shipment s) {
        System.out.printf(
            Locale.US,
            "Service: %-10s | Customer: %-15s | Weight: %.2f kg | Zone: %-8s | Charge: Rs. %.2f | ETA: %s%n",
            s.getServiceName(),
            s.getCustomerName(),
            s.getWeightKg(),
            s.getZone().name(),
            s.calculateCharge(),
            s.getDeliveryWindow()
        );
    }

    private static double parseWeight(String raw) throws InvalidInputException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidInputException("Parcel weight is required.");
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Weight must be a valid number (e.g., 2.5).");
        }
    }

    private static String shipmentToJson(Shipment s) {
        return String.format(
            Locale.US,
            "{\"service\":\"%s\",\"customer\":\"%s\",\"weightKg\":%.2f,\"zone\":\"%s\",\"zoneLabel\":\"%s\","
                + "\"baseFee\":%.2f,\"ratePerKg\":%.2f,\"multiplier\":%.2f,\"charge\":%.2f,\"deliveryWindow\":\"%s\"}",
            escapeJson(s.getServiceName()),
            escapeJson(s.getCustomerName()),
            s.getWeightKg(),
            s.getZone().name(),
            escapeJson(s.getZone().getDisplayName()),
            s.getBaseFee(),
            s.getRatePerKg(),
            s.getZone().getMultiplier(),
            s.calculateCharge(),
            escapeJson(s.getDeliveryWindow())
        );
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(key, val);
            }
        }
        return map;
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}