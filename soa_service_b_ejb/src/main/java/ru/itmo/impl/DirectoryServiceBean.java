//
//
//package ru.itmo.impl;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.ejb.Stateless;
//import org.jboss.ejb3.annotation.Pool;
//import ru.itmo.api.DirectoryServiceRemote;
//
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Stateless
//@Pool("directory-pool")
//public class DirectoryServiceBean implements DirectoryServiceRemote {
//
//    private static final ObjectMapper MAPPER = new ObjectMapper();
//    private static final String SERVICE_A_BASE =
//            System.getProperty("SERVICE_A_URL", "http://haproxy:8080");
//
//    @Override
//    public String findDragonByCaveDepth(boolean max, int page, int size) {
//        try {
//            HttpClient client = HttpClient.newHttpClient();  // Создаем при каждом вызове
//
//            Map<String, Object> requestBody = new HashMap<>();
//            requestBody.put("page", page);
//            requestBody.put("size", size);
//
//            List<Map<String, String>> sortList = new ArrayList<>();
//            Map<String, String> sort = new HashMap<>();
//            sort.put("by", "coordinates.x");
//            sort.put("order", max ? "desc" : "asc");
//            sortList.add(sort);
//            requestBody.put("sort", sortList);
//
//            String json = MAPPER.writeValueAsString(requestBody);
//
//            HttpRequest req = HttpRequest.newBuilder()
//                    .uri(URI.create(SERVICE_A_BASE + "/dragons/search"))
//                    .timeout(Duration.ofSeconds(10))
//                    .header("Content-Type", "application/json")
//                    .POST(HttpRequest.BodyPublishers.ofString(json))
//                    .build();
//
//            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
//
//            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
//                return resp.body();
//            }
//            throw new RuntimeException("Service A responded with " + resp.statusCode());
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to call Service A", e);
//        }
//    }
//
//    @Override
//    public String moveTeamToCave(String teamId, double caveId, int page, int size) {
//        try {
//            HttpClient client = HttpClient.newHttpClient();  // Создаем при каждом вызове
//
//            // Первый запрос: поиск дракона
//            Map<String, Object> requestBody = new HashMap<>();
//            requestBody.put("page", page);
//            requestBody.put("size", size);
//
//            Map<String, Object> filters = new HashMap<>();
//            filters.put("coordinatesY", caveId);
//            requestBody.put("filters", filters);
//
//            String json = MAPPER.writeValueAsString(requestBody);
//
//            HttpRequest searchReq = HttpRequest.newBuilder()
//                    .uri(URI.create(SERVICE_A_BASE + "/dragons/search"))
//                    .timeout(Duration.ofSeconds(10))
//                    .header("Content-Type", "application/json")
//                    .POST(HttpRequest.BodyPublishers.ofString(json))
//                    .build();
//
//            HttpResponse<String> searchResp = client.send(searchReq, HttpResponse.BodyHandlers.ofString());
//
//            if (searchResp.statusCode() >= 200 && searchResp.statusCode() < 300) {
//                Map<String, Object> response = MAPPER.readValue(searchResp.body(), Map.class);
//                List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
//
//                if (items == null || items.isEmpty()) {
//                    Map<String, Object> result = new HashMap<>();
//                    result.put("teamId", teamId);
//                    result.put("caveId", caveId);
//                    result.put("success", false);
//                    result.put("message", "Пещера пуста - драконов не обнаружено");
//                    return MAPPER.writeValueAsString(result);
//                }
//
//                Map<String, Object> dragon = items.get(0);
//                Long dragonId = ((Number) dragon.get("id")).longValue();
//
//                // Второй запрос: удаление дракона
//                HttpRequest deleteReq = HttpRequest.newBuilder()
//                        .uri(URI.create(SERVICE_A_BASE + "/dragons/" + dragonId))
//                        .timeout(Duration.ofSeconds(10))
//                        .DELETE()
//                        .build();
//
//                HttpResponse<String> deleteResp = client.send(deleteReq, HttpResponse.BodyHandlers.ofString());
//
//                if (deleteResp.statusCode() >= 200 && deleteResp.statusCode() < 300) {
//                    Map<String, Object> result = new HashMap<>();
//                    result.put("teamId", teamId);
//                    result.put("caveId", caveId);
//                    result.put("success", true);
//                    result.put("killedDragonId", dragonId);
//                    result.put("killedDragonName", dragon.get("name"));
//                    result.put("message", String.format("Команда '%s' успешно уничтожила дракона '%s' в пещере %.0f!",
//                            teamId, dragon.get("name"), caveId));
//                    return MAPPER.writeValueAsString(result);
//                } else {
//                    throw new RuntimeException("Failed to delete dragon, status: " + deleteResp.statusCode());
//                }
//            } else {
//                throw new RuntimeException("Service A search responded with " + searchResp.statusCode());
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to move team to cave", e);
//        }
//    }
//}


package ru.itmo.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ejb.Stateless;
import org.jboss.ejb3.annotation.Pool;
import ru.itmo.api.DirectoryServiceRemote;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;


@Stateless
@Pool("directory-pool")
public class DirectoryServiceBean implements DirectoryServiceRemote {


    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SERVICE_A_BASE =
            System.getProperty("SERVICE_A_URL", "http://haproxy:8080");


    @Override
    public String findDragonByCaveDepth(boolean max, int page, int size) {
        try {
            HttpClient client = HttpClient.newHttpClient();


            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("page", page);
            requestBody.put("size", size);


            List<Map<String, String>> sortList = new ArrayList<>();
            Map<String, String> sort = new HashMap<>();
            sort.put("by", "coordinates.x");  // по x координате
            sort.put("order", max ? "desc" : "asc");
            sortList.add(sort);
            requestBody.put("sort", sortList);


            String json = MAPPER.writeValueAsString(requestBody);


            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(SERVICE_A_BASE + "/dragons/search"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();


            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());


            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                // Парсим в Map, чтобы игнорировать поле "items"
                Map<String, Object> responseMap = MAPPER.readValue(resp.body(), Map.class);
                List<Map<String, Object>> items = (List<Map<String, Object>>) responseMap.get("items");
                if (items == null || items.isEmpty()) {
                    return "{\"message\":\"Драконов не найдено\"}";
                }
                return MAPPER.writeValueAsString(items.get(0));  // возвращаем первого дракона
            }


            throw new RuntimeException("Service A responded with " + resp.statusCode());
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Service A", e);
        }
    }


    @Override
    public String moveTeamToCave(String teamId, double caveId, int page, int size) {
        try {
            HttpClient client = HttpClient.newHttpClient();


            // Поиск драконов в пещере по coordinates.y
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("page", page);
            requestBody.put("size", size);


            Map<String, Object> filters = new HashMap<>();
            filters.put("coordinatesY", caveId);
            requestBody.put("filters", filters);


            String json = MAPPER.writeValueAsString(requestBody);


            HttpRequest searchReq = HttpRequest.newBuilder()
                    .uri(URI.create(SERVICE_A_BASE + "/dragons/search"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();


            HttpResponse<String> searchResp = client.send(searchReq, HttpResponse.BodyHandlers.ofString());


            if (searchResp.statusCode() >= 200 && searchResp.statusCode() < 300) {
                Map<String, Object> response = MAPPER.readValue(searchResp.body(), Map.class);
                List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");


                if (items == null || items.isEmpty()) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("teamId", teamId);
                    result.put("caveId", caveId);
                    result.put("success", false);
                    result.put("message", "Пещера пуста - драконов не обнаружено");
                    return MAPPER.writeValueAsString(result);
                }


                // Выбираем случайного дракона
                Map<String, Object> dragon = items.get(new Random().nextInt(items.size()));
                Long dragonId = ((Number) dragon.get("id")).longValue();


                // Удаляем дракона
                HttpRequest deleteReq = HttpRequest.newBuilder()
                        .uri(URI.create(SERVICE_A_BASE + "/dragons/" + dragonId))
                        .timeout(Duration.ofSeconds(10))
                        .DELETE()
                        .build();


                HttpResponse<String> deleteResp = client.send(deleteReq, HttpResponse.BodyHandlers.ofString());


                if (deleteResp.statusCode() >= 200 && deleteResp.statusCode() < 300) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("teamId", teamId);
                    result.put("caveId", caveId);
                    result.put("success", true);
                    result.put("killedDragonId", dragonId);
                    result.put("killedDragonName", dragon.get("name"));
                    result.put("message", String.format(
                            "Команда '%s' успешно уничтожила дракона '%s' в пещере %.0f!",
                            teamId, dragon.get("name"), caveId));
                    return MAPPER.writeValueAsString(result);
                } else {
                    throw new RuntimeException("Failed to delete dragon, status: " + deleteResp.statusCode());
                }
            } else {
                throw new RuntimeException("Service A search responded with " + searchResp.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to move team to cave", e);
        }
    }
}





