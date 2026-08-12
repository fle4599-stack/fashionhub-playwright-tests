package playwright;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class GitHubPullRequestsToCsv {

    public static void main(String[] args) throws IOException {
        try (Playwright playwright = Playwright.create()) {
            APIRequestContext request = playwright.request().newContext();

            // CSV file creation
            try (PrintWriter writer = new PrintWriter(new FileWriter("open_pull_requests.csv"))) {
                // table header
                writer.println("PR Name,Created Date,Author");

                int page = 1;
                boolean hasMore = true;

                while (hasMore) {
                    String url = String.format(
                            "https://api.github.com/repos/appwrite/appwrite/pulls?state=open&per_page=100&page=%d",
                            page
                    );

                    APIResponse response = request.get(url);
                    if (response.status() != 200) {
                        System.err.println("HTTP Error: " + response.status());
                        break;
                    }

                    // parse response using Gson
                    JsonArray prs = JsonParser.parseString(response.text()).getAsJsonArray();

                    if (prs.isEmpty()) {
                        hasMore = false;
                        break;
                    }

                    for (JsonElement element : prs) {
                        JsonObject pr = element.getAsJsonObject();

                        // extract fields
                        String title = pr.get("title").getAsString().replace("\"", "\"\""); // hide " for CSV
                        String createdAt = pr.get("created_at").getAsString();
                        String author = pr.getAsJsonObject("user").get("login").getAsString();

                        // add line to CSV
                        writer.printf("\"%s\",\"%s\",\"%s\"%n", title, createdAt, author);
                    }

                    System.out.println("Page " + page + " processed. Found PR: " + prs.size());
                    page++;
                }
            }

            System.out.println("Done! Result saved to open_pull_requests.csv");
        }
    }
}