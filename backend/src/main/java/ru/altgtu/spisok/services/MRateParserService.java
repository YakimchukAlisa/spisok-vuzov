package ru.altgtu.spisok.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class MRateParserService {

    private static final String JSON_URL = "https://m-rating.ru/data/ratings-2026.json";

    public record MRateRow(
            int rank,
            String vuzName,
            String code,
            String category,
            Double score,
            int monthNumber,
            String monthName
    ) {}

    private static final List<String> CATEGORIES = List.of(
            "consolidated", "smi", "social", "vk", "tg", "ok", "rt", "site", "agenda"
    );

    public List<MRateRow> parse() throws Exception {
        RestTemplate rest = new RestTemplate();
        String json = rest.getForObject(JSON_URL, String.class);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        List<MRateRow> result = new ArrayList<>();

        // 1. Находим последний непустой месяц
        JsonNode months = root.path("months");
        JsonNode lastMonth = null;
        for (JsonNode m : months) {
            JsonNode items = m.path("items");
            if (items.size() == 0) continue;

            // Проверяем, что хотя бы у одного вуза есть непустой score хоть в одной категории
            boolean hasData = false;
            for (JsonNode item : items) {
                JsonNode scores = item.path("scores");
                if (scores.isMissingNode()) continue;
                for (String category : CATEGORIES) {
                    JsonNode s = scores.path(category);
                    if (!s.isNull() && !s.isMissingNode() && s.asDouble() > 0) {
                        hasData = true;
                        break;
                    }
                }
                if (hasData) break;
            }

            if (hasData) lastMonth = m;
        }
        if (lastMonth == null) {
            System.out.println("M-RATE: нет месяцев с заполненными данными");
            return result;
        }

        int monthNumber = lastMonth.path("number").asInt();
        String monthName = lastMonth.path("name").asText();
        JsonNode items = lastMonth.path("items");
        System.out.println("=== M-RATE DEBUG ===");
        System.out.println("months: " + months.size());
        if (lastMonth != null) {
            System.out.println("lastMonth: " + lastMonth.path("name").asText()
                    + " (number=" + lastMonth.path("number").asInt() + ")");
            System.out.println("items: " + items.size());
            if (items.size() > 0) {
                JsonNode first = items.get(0);
                System.out.println("first item: " + first.path("name").asText());
                System.out.println("first scores: " + first.path("scores"));
            }
        }
        // 2. Для каждой категории — свой список, своя сортировка, свой ранг
        for (String category : CATEGORIES) {
            List<Map.Entry<JsonNode, Double>> entries = new ArrayList<>();

            for (JsonNode item : items) {
                JsonNode scoreNode = item.path("scores").path(category);
                if (scoreNode.isNull() || scoreNode.isMissingNode()) continue;
                double score = scoreNode.asDouble();
                if (score <= 0) continue;
                entries.add(Map.entry(item, score));
            }

            entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

            int rank = 1;
            for (Map.Entry<JsonNode, Double> e : entries) {
                String name = e.getKey().path("name").asText();
                String code = e.getKey().path("code").asText();
                result.add(new MRateRow(
                        rank++,
                        name,
                        code,
                        category,
                        e.getValue(),
                        monthNumber,
                        monthName
                ));
            }
        }

        return result;
    }
}