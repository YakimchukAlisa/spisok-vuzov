package ru.altgtu.spisok.services;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class RaexParserService {

    private static final String BASE_URL =
            "https://raex-rr.com/education/russian_universities/top-100_universities/";

    public record RaexRow(
            int rank,
            String vuzName,
            String lastYearRank,
            String score,
            String educationRank,
            String demandRank,
            String scienceRank
    ) {}

    public List<RaexRow> parse(int year) throws IOException {
        String url = BASE_URL + year + "/";

        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                        + "AppleWebKit/537.36 (KHTML, like Gecko) "
                        + "Chrome/120.0 Safari/537.36")
                .timeout(15_000)
                .get();

        Elements rows = doc.select("table.rrp_table tbody.list > tr");
        List<RaexRow> result = new ArrayList<>();

        for (Element row : rows) {
            Elements ths = row.select("> th.ranking_content");
            Elements tds = row.select("> td.ranking_content");

            if (ths.size() < 2 || tds.size() < 5) continue;

            String rankStr = ths.get(0).attr("data-content").trim();
            String name = ths.get(1).attr("data-content").trim();
            if (name.isEmpty()) continue;

            String lastYear = tds.get(0).text().trim();
            String score = tds.get(1).text().trim();
            String edu = tds.get(2).text().trim();
            String demand = tds.get(3).text().trim();
            String science = tds.get(4).text().trim();

            int rank;
            try {
                rank = Integer.parseInt(rankStr);
            } catch (NumberFormatException e) {
                continue;
            }

            result.add(new RaexRow(rank, name, lastYear, score, edu, demand, science));
        }

        return result;
    }
}