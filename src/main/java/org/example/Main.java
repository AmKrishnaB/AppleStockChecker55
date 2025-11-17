package org.example;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.*;
import java.util.concurrent.TimeUnit;


public class Main {

    private static final String BASE_URL = "https://www.apple.com/in/shop/fulfillment-messages";
    private static final String[] PRODUCT_IDS = {
            "MG6M4HN/A", "MG6N4HN/A", "MG6L4HN/A", "MG6K4HN/A", "MG6J4HN/A"
    };

    // Multiple locations
    private static final String[] LOCATIONS = {
            "110091", "400012"  // Add more zip codes here
    };

    // Telegram
    private static final String TELEGRAM_BOT_TOKEN = "8323369938:AAG7yZPTQi5_YpnOkNVRh15jWfWhJnBDciM";
    private static final List<String> TELEGRAM_CHAT_IDS = List.of(
            "539844286",
            "446723071",
            "585823941"
    );

    private static String activeCookie = "";


    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting Apple Stock Checker...");

        while (true) {
            try {
                for (String location : LOCATIONS) {
                    checkStock(location);
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }

            TimeUnit.SECONDS.sleep(10);
        }
    }

    private static void checkStock(String location) {
        String url = BASE_URL + "?fae=true&pl=true&mts.0=regular&mts.1=compact";

        // Add all product parts dynamically
        for (int i = 0; i < PRODUCT_IDS.length; i++) {
            url += "&parts." + i + "=" + PRODUCT_IDS[i];
        }
        url += "&location=" + location;

        Response response = RestAssured
                .given()
                .relaxedHTTPSValidation()
                .header("authority", "www.apple.com")
                .header("method", "GET")
                .header("scheme", "https")
                .header("cookie", activeCookie)
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                .header("accept-encoding", "gzip, deflate, br, zstd")
                .header("accept-language", "en-GB,en;q=0.9")
                .header("cache-control", "max-age=0")
                .header("dnt", "1")
                .header("priority", "u=0, i")
                .header("sec-ch-ua", "\"Google Chrome\";v=\"141\", \"Not?A_Brand\";v=\"8\", \"Chromium\";v=\"141\"")
                .header("sec-ch-ua-mobile", "?0")
                .header("sec-ch-ua-platform", "\"Windows\"")
                .header("sec-fetch-dest", "document")
                .header("sec-fetch-mode", "navigate")
                .header("sec-fetch-site", "none")
                .header("sec-fetch-user", "?1")
                .header("upgrade-insecure-requests", "1")
                .header("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36")
                .when()
                .get(url)
                .then()
                .extract()
                .response();

        if (response.getStatusCode() != 200) {
            System.out.println("Status code:" + response.getStatusCode());
            activeCookie = AppleCookieFetcher.fetchCookieHeader();
            sendErrorTelegram(response.getStatusCode());
            throw new RuntimeException("Non-200 response");
        }

        JsonPath json = response.jsonPath();
        List<Map<String, Object>> stores = json.getList("body.content.pickupMessage.stores");

        if (stores == null || stores.isEmpty()) {
            System.out.println("No stores found for location " + location);
            return;
        }

        for (Map<String, Object> store : stores) {
            String storeName = (String) store.get("storeName");
            Map<String, Object> partsAvailability = (Map<String, Object>) store.get("partsAvailability");

            for (String part : PRODUCT_IDS) {
                if (partsAvailability.containsKey(part)) {
                    Map<String, Object> product = (Map<String, Object>) partsAvailability.get(part);
                    String pickupDisplay = (String) product.get("pickupDisplay");

                    String productTitle = json.getString(
                            "body.content.pickupMessage.stores[0].partsAvailability['" + part + "'].messageTypes.regular.storePickupProductTitle"
                    );

                    System.out.println(location + " | " + storeName + " | " + productTitle + " | pickup=" + pickupDisplay);

                    if ("available".equalsIgnoreCase(pickupDisplay) ||
                            "eligible".equalsIgnoreCase(pickupDisplay)) {
                        sendTelegramMessage(productTitle, storeName, part, location);
                    }
                }
            }
        }
    }

    private static void sendErrorTelegram(int statusCode) {
        String message = "❌ <b>Stock Checker Error</b>\nApple API returned status <b>" + statusCode + "</b>\nRetrying with new cookie";

        for (String chatId : TELEGRAM_CHAT_IDS) {
            Map<String, Object> body = new HashMap<>();
            body.put("chat_id", chatId);
            body.put("text", message);
            body.put("parse_mode", "HTML");

            RestAssured.given()
                    .relaxedHTTPSValidation()
                    .header("Content-Type", "application/json")
                    .body(body)
                    .post("https://api.telegram.org/bot" + TELEGRAM_BOT_TOKEN + "/sendMessage");
        }

        System.out.println("Sent error alert to Telegram");
    }

    private static void sendTelegramMessage(String productTitle, String storeName, String partNumber, String location) {
        try {
            String appleUrl = String.format(
                    "https://www.apple.com/in/shop/fulfillment-messages?fae=true&pl=true&parts.0=%s&location=%s",
                    partNumber, location
            );

            String message = String.format(
                    "✅ <b>%s</b> is available at <b>%s</b> (Zip: <b>%s</b>)\n<a href=\"%s\">Check on Apple Store</a>",
                    productTitle, storeName, location, appleUrl
            );

            for (String chatId : TELEGRAM_CHAT_IDS) {
                Map<String, Object> body = new HashMap<>();
                body.put("chat_id", chatId);
                body.put("text", message);
                body.put("parse_mode", "HTML");

                RestAssured.given()
                        .relaxedHTTPSValidation()
                        .header("Content-Type", "application/json")
                        .body(body)
                        .post("https://api.telegram.org/bot" + TELEGRAM_BOT_TOKEN + "/sendMessage");
            }

            System.out.println("Sent alert for " + productTitle + " at " + location);

        } catch (Exception e) {
            System.err.println("Failed to send Telegram message: " + e.getMessage());
        }
    }
}
