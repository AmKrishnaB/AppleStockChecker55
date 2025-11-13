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
    private static final String TELEGRAM_CHAT_ID = "539844286";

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
                .header("path", "/in/shop/fulfillment-messages?fae=true&pl=true&mts.0=regular&mts.1=compact&parts.0=MG6J4HN/A&location=110091")
                .header("scheme", "https")
                .header("accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                .header("accept-encoding", "gzip, deflate, br, zstd")
                .header("accept-language", "en-GB,en;q=0.9,de-IN;q=0.8,de;q=0.7,it-IN;q=0.6,it;q=0.5,es-IN;q=0.4,es;q=0.3,fr-IN;q=0.2,fr;q=0.1,en-US;q=0.1")
                .header("cache-control", "max-age=0")
                .header("cookie", "geo=IN; dssid2=a16622e0-1c4c-41bd-ac6a-504f0271160d; dssf=1; as_pcts=2FS_b-BKQMHCp7ewMTgLBFblJfduZq8x84e_htiJJaoezQ24UYWKpm_rpOi4asOuG5mZEkfL07WT5k5XIO8jV_b39YORIJVtAazHso02Gy+Lty; as_dc=ucp5; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; s_fid=7C6B9E6687DBB054-0676EDA10FA62B2B; s_cc=true; s_vi=[CS]v1|348B05BD0A33ECC0-60001A4BE629CF01[CE]; as_atb=1.0|MjAyNS0xMS0xMyAwODo0Njo1MA|6bf59b1bc926897c4044f6bbc671d086d3a848ee; sh_spksy=.; shld_bt_ck=Hx3xL1Ot3YZ1mY5ge5fWBQ|1763059612|nDaztaUoQeQfkubGPZTlJV69gtCoya9lUuVRGrIEw5X4Jq2Ykza5Sq7fvCoWnDmF68k3YaDljAitkDQXlDcWcfVXuShEf_UDtFQhGT_tnX2DTN-a_fH4yIglfq4yCpX8YTXslAEXh5WuKuHedGqTuieYXgdhtSkv7tjpwoCGeW-ibPnqPbB0ByCYtK_vhbKaz8kBSQuiFEDmGDV_MgCnS1zLB8hf73uwpDWqBd8v7HkM_WTh44X8-eW1sI4DTqsagudHzDojrjfq1RC8ix_eM2JQ_5zq9vsYxHsLLsv4IaxnKeohiyXPwSWwaURqccMcTxenmq4XWcTcp7xga1ShSg|oOB2C1PabdoKGutCbiBLCp2kpFA; as_gloc=6b578ee24afcd15c9643f51b1d2568b8ae063e7a2fa6a026ca063f43274bf2d2001526aed95d4fa74275c271e6c1d5bd86ad4e3133ab6f042fc609554f89a10b8528a7024d04c7e4409d56b7b93387525070393bacd201f71b108f54bb8e3874; as_rumid=ff190792-f125-4326-87b0-9077d5e6547c; as_uct=0; s_sq=%5B%5BB%5D%5D; rtsid=%7BIN%3D%7Bt%3Da%3Bi%3DR756%3B%7D%3B%7D; shld_bt_m=fUJ3limoaS6Y0ZkBEaVqgA|1763059716|mTu93iFQUh4Y80Rfa-wDtw|IvJOLLPwqyIpmjtyS3sWbkUY4Mg")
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

            Map<String, Object> body = new HashMap<>();
            body.put("chat_id", TELEGRAM_CHAT_ID);
            body.put("text", message);
            body.put("parse_mode", "HTML"); // important for clickable link & bold text

            RestAssured.given()
                    .relaxedHTTPSValidation()
                    .header("Content-Type", "application/json")
                    .body(body)
                    .post("https://api.telegram.org/bot" + TELEGRAM_BOT_TOKEN + "/sendMessage");

            System.out.println("✅ Telegram alert sent for " + productTitle);
        } catch (Exception e) {
            System.err.println("❌ Failed to send Telegram message: " + e.getMessage());
        }
    }

}
