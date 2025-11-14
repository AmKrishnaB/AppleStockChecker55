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
    private static final String LOCATION = "110091";

    // Telegram bot details
    private static final String TELEGRAM_BOT_TOKEN = "8323369938:AAG7yZPTQi5_YpnOkNVRh15jWfWhJnBDciM";
    private static final List<String> TELEGRAM_CHAT_IDS = List.of(
            "539844286",     // you
            "446723071"   // piyush
    );


    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting Apple Stock Checker...");

        while (true) {
            try {
                checkStock();
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
            // Check every 10 minutes
            TimeUnit.SECONDS.sleep(30);
        }
    }

    private static void checkStock() {
        String url = BASE_URL + "?fae=true&pl=true&mts.0=regular&mts.1=compact";

        // Add all product parts dynamically
        for (int i = 0; i < PRODUCT_IDS.length; i++) {
            url += "&parts." + i + "=" + PRODUCT_IDS[i];
        }
        url += "&location=" + LOCATION;

        Response response = RestAssured
                .given()
                .relaxedHTTPSValidation()
                .header("authority", "www.apple.com")
                .header("method", "GET")
                .header("scheme", "https")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                .header("accept-encoding", "gzip, deflate, br, zstd")
                .header("accept-language", "en-GB,en;q=0.9,de-IN;q=0.8,de;q=0.7,it-IN;q=0.6,it;q=0.5,es-IN;q=0.4,es;q=0.3,fr-IN;q=0.2,fr;q=0.1,en-US;q=0.1")
                .header("cache-control", "max-age=0")
                .header("cookie", "geo=IN; dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_dc=ucp5; as_rumid=d62710cb-f958-4693-8ce5-aa87c5620d19; s_cc=true; as_pcts=dB9cBMmnuLkI+gO909pc3d8Rb8eyq1ujYeMv_PD3jukAKcffLqgzI1Gg-DDwpdWB4:l9Pjrul6fPi82NOhLnwmFt-wA3HSh+2_0BivyNFYdyHAJa6A49GkcXPc1OT323iqBrxYMuCh0UXcA+wpxIl487tumlkuVbRxi1NhmdZ+a8EQ4aUcF; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_gloc=dad6a246c25001f42f721c3fff7fc5e2ec96cb4e2b5f10e0431651889080e3e14b0201709abb20d4b1005474767fc461ec6a1f21e027451bd7589fa694622c2b64b1771b2b93fce25ae45688f83a1867dd62a4a8c029add9df7488ca3fb9b48b; as_uct=0; rtsid=%7BIN%3D%7Bt%3Da%3Bi%3DR756%3B%7D%3B%7D; s_fid=5FC8D82F3ADB97CE-2CE212F008075194; s_vi=[CS]v1|348B706E67E6FCB5-600014684087F6D9[CE]; sh_spksy=.; shld_bt_ck=jHR5aChYFJGe4ZS0rIQWtg|1763114245|xiLyfs90GNScSP6fnJP_Deqfp6tk202b8pVBk9IGXld1mHwJYvD_h99IaE4dNz2-_I5DSE70uZmNoqJfwYm6pYKwvvf3aSxhFAMTwOmwJfu2mGTQqunRcHl7iKwpsNVgO8r-MN7Ssr6OLBvOly2-uwg6O8t4fG2Rovmd2lMvqBALleHExk5zC8pTdQIva6q-eDQLjX-SZHE9GAf22FRQUrydBg7_LNlqDNB5FoLiije0HjZpe3hdw-cCPmOfWS1aZ94mvOIxZdRe_IOeH9wxGbTquRRXXP-8ns05oQXnPUDH1U28DN7_TQTlA2OmNypNggE0OTvgQmbvI3HkcBG5rQ|B22OwTMjVGK9jjsgNjWOJySSGhk; as_atb=1.0|MjAyNS0xMS0xMyAxMTo1NzoyOQ|d179930b3ba1e1f8f91fa5013b2eaf178627f349; s_sq=%5B%5BB%5D%5D; shld_bt_m=Bzra1bb7MKQC84fwDFffWA|1763114557|O8zjNa0e0Ut3BLtBO40DdQ|3N6YNcwgt8IfJSV9uBdaUWcEOn0")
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

        JsonPath json = response.jsonPath();

        if(response.getStatusCode()==200){
            List<Map<String, Object>> stores = json.getList("body.content.pickupMessage.stores");

            if (stores == null || stores.isEmpty()) {
                System.out.println("No stores found for location " + LOCATION);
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

                        System.out.println(storeName + " | " + productTitle + " | pickupDisplay=" + pickupDisplay);

                        if ("available".equalsIgnoreCase(pickupDisplay) ||
                                "eligible".equalsIgnoreCase(pickupDisplay)) {
                            sendTelegramMessage(productTitle, storeName, part);

                        }
                    }
                }
            }
        } else {
            System.out.println("Status code:" + response.getStatusCode());
            throw new RuntimeException("Fed up");
        }

    }


    private static void sendTelegramMessage(String productTitle, String storeName, String partNumber) {
        try {
            String appleUrl = String.format(
                    "https://www.apple.com/in/shop/fulfillment-messages?fae=true&pl=true&parts.0=%s&location=%s",
                    partNumber, LOCATION
            );

            String message = String.format(
                    "✅ <b>%s</b> is now available for pickup at <b>%s</b>\n<a href=\"%s\">Check on Apple Store</a>",
                    productTitle, storeName, appleUrl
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

                System.out.println("📨 Sent alert to chatId: " + chatId);
            }

            System.out.println("✅ Telegram alert sent for " + productTitle);

        } catch (Exception e) {
            System.err.println("❌ Failed to send Telegram message: " + e.getMessage());
        }
    }


}
