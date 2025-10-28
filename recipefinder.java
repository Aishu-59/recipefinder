import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class recipefinder {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        server.createContext("/recipes", new RecipesHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port 8081");
    }

    static class RecipesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                URI requestURI = exchange.getRequestURI();
                String query = requestURI.getQuery();
                Map<String, String> params = parseQuery(query);
                String ingredients = params.get("ingredients");
                String response = getRecipes(ingredients);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }

        private Map<String, String> parseQuery(String query) {
            Map<String, String> params = new HashMap<>();
            if (query != null) {
                String[] pairs = query.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        params.put(keyValue[0], keyValue[1]);
                    }
                }
            }
            return params;
        }

        private String getRecipes(String ingredients) {
            if (ingredients == null || ingredients.isEmpty()) {
                return "[]";
            }
            String[] ingredientList = ingredients.split(",");
            List<String> ingList = Arrays.asList(ingredientList);

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            // Mock recipes based on ingredients
            if (ingList.contains("tomato")) {
                if (!first) json.append(",");
                json.append("{\"title\":\"Tomato Pasta\",\"description\":\"A simple pasta dish with fresh tomatoes.\"}");
                first = false;
            }
            if (ingList.contains("onion")) {
                if (!first) json.append(",");
                json.append("{\"title\":\"Onion Soup\",\"description\":\"Hearty soup made with caramelized onions.\"}");
                first = false;
            }
            if (ingList.contains("garlic")) {
                if (!first) json.append(",");
                json.append("{\"title\":\"Garlic Bread\",\"description\":\"Crispy bread topped with garlic butter.\"}");
                first = false;
            }
            if (ingList.contains("chicken")) {
                if (!first) json.append(",");
                json.append("{\"title\":\"Chicken Stir Fry\",\"description\":\"Quick stir fry with chicken and vegetables.\"}");
                first = false;
            }
            if (ingList.contains("beef")) {
                if (!first) json.append(",");
                json.append("{\"title\":\"Beef Stew\",\"description\":\"Slow-cooked beef with vegetables.\"}");
                first = false;
            }
            // Default recipe if no matches
            if (first) {
                json.append("{\"title\":\"Basic Salad\",\"description\":\"A fresh salad with available ingredients.\"}");
            }
            json.append("]");
            return json.toString();
        }
    }
}
