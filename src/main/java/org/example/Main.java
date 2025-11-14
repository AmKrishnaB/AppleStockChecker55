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
            "539844286",
            "446723071"
    );

    // Pool of Cookies (add 10–20 here)
    private static final List<String> COOKIE_POOL = List.of(
            "dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_uct=0; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_pcts=a2Azn029-OZkf_klTGFrNknn9KrU5gAf5GJq2d_lnuA2KOkYvtR:g5ma4CUuWv8lzkLnz3HXXxbJAGbM_sefsHjL5C3ZxIQWiuN:PasDGR+_8k; geo=IN; s_cc=true; as_rumid=34707933-be2b-4a9a-b8f6-a5b463b9ef86; as_gloc=a77d99c7b6d9e60f974c700ea7a023fb4312c178f8c4e2e9a696d10a2aad8628aeda61ecbead8a3c97b2a4a8106c1f447efb1d5e733f61c32cffbaad4166811a917b365e1e67750a1fe753b4bf339c1013375ebbfe0c7c2a8b803b392ff476ca; as_dc=ucp5; s_fid=5754936BC8C59D64-1EB612176CEA4551; s_vi=[CS]v1|348BAEC3CF25041F-400019027B5BF9FA[CE]; sh_spksy=.; shld_bt_ck=qm_nhIsT7tWiDog9RXoOxg|1763146179|kl_5bFRKLaHhVnEN85zwKqRywB9rloEX55KPcUWJOqFGSkWF9h4m8J8j_TiEiYilPreGt6H1Bt_oBy0xG4HuFXsmV53Rsm41qxpka38mD01k_clqEotPVk93ZNSAgnmAgscsC1JPp7sSoSQb7ApzvonAXmF2c8jVN15uQ75zt5bb0Zg8yv8qke2F5tPqGjTgEqqkYYp182HAqyZLW3vBD2N_sNyAEf5vNy-Ih-KbBRddlmeklr86gHWMiHex2o8QHEvQZs2BRqv2w2_q510CcvhugKvOkQxHZLT4etW_JxVQrsELGsUQtXsGJxfO71uvZaX5Dp_BjOjrowaxH2GQHQ|Bs580lYLWJGaN-6C4_8PkD6c-MY; as_atb=1.0|MjAyNS0xMS0xNCAwODo0OTo0MQ|d1ffdc277457cd6b18e274cf1dc630ccd19b5084; s_sq=%5B%5BB%5D%5D; shld_bt_m=d7Uuu5iaGPMsaTmi8B1wHQ|1763146196|v-jVz9Yv2-gX0RUbO62KwQ|GYw1aYJKvg25fRYBHtcjd24SIHI",
            "dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_uct=0; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_pcts=a2Azn029-OZkf_klTGFrNknn9KrU5gAf5GJq2d_lnuA2KOkYvtR:g5ma4CUuWv8lzkLnz3HXXxbJAGbM_sefsHjL5C3ZxIQWiuN:PasDGR+_8k; geo=IN; s_cc=true; as_rumid=34707933-be2b-4a9a-b8f6-a5b463b9ef86; as_gloc=a77d99c7b6d9e60f974c700ea7a023fb4312c178f8c4e2e9a696d10a2aad8628aeda61ecbead8a3c97b2a4a8106c1f447efb1d5e733f61c32cffbaad4166811a917b365e1e67750a1fe753b4bf339c1013375ebbfe0c7c2a8b803b392ff476ca; as_dc=ucp5; s_fid=5754936BC8C59D64-1EB612176CEA4551; s_vi=[CS]v1|348BAEC3CF25041F-400019027B5BF9FA[CE]; sh_spksy=.; shld_bt_ck=qm_nhIsT7tWiDog9RXoOxg|1763146179|kl_5bFRKLaHhVnEN85zwKqRywB9rloEX55KPcUWJOqFGSkWF9h4m8J8j_TiEiYilPreGt6H1Bt_oBy0xG4HuFXsmV53Rsm41qxpka38mD01k_clqEotPVk93ZNSAgnmAgscsC1JPp7sSoSQb7ApzvonAXmF2c8jVN15uQ75zt5bb0Zg8yv8qke2F5tPqGjTgEqqkYYp182HAqyZLW3vBD2N_sNyAEf5vNy-Ih-KbBRddlmeklr86gHWMiHex2o8QHEvQZs2BRqv2w2_q510CcvhugKvOkQxHZLT4etW_JxVQrsELGsUQtXsGJxfO71uvZaX5Dp_BjOjrowaxH2GQHQ|Bs580lYLWJGaN-6C4_8PkD6c-MY; as_atb=1.0|MjAyNS0xMS0xNCAwODo0OTo0MQ|d1ffdc277457cd6b18e274cf1dc630ccd19b5084; s_sq=%5B%5BB%5D%5D; shld_bt_m=d7Uuu5iaGPMsaTmi8B1wHQ|1763146204|HQwxJwYLzX7oPeKJtNQ8NA|eGVT4jAcGk77NZeo07IXFnBKYkM",
            "dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_uct=0; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_pcts=a2Azn029-OZkf_klTGFrNknn9KrU5gAf5GJq2d_lnuA2KOkYvtR:g5ma4CUuWv8lzkLnz3HXXxbJAGbM_sefsHjL5C3ZxIQWiuN:PasDGR+_8k; geo=IN; s_cc=true; as_rumid=34707933-be2b-4a9a-b8f6-a5b463b9ef86; as_gloc=a77d99c7b6d9e60f974c700ea7a023fb4312c178f8c4e2e9a696d10a2aad8628aeda61ecbead8a3c97b2a4a8106c1f447efb1d5e733f61c32cffbaad4166811a917b365e1e67750a1fe753b4bf339c1013375ebbfe0c7c2a8b803b392ff476ca; as_dc=ucp5; s_fid=5754936BC8C59D64-1EB612176CEA4551; s_vi=[CS]v1|348BAEC3CF25041F-400019027B5BF9FA[CE]; sh_spksy=.; shld_bt_ck=qm_nhIsT7tWiDog9RXoOxg|1763146179|kl_5bFRKLaHhVnEN85zwKqRywB9rloEX55KPcUWJOqFGSkWF9h4m8J8j_TiEiYilPreGt6H1Bt_oBy0xG4HuFXsmV53Rsm41qxpka38mD01k_clqEotPVk93ZNSAgnmAgscsC1JPp7sSoSQb7ApzvonAXmF2c8jVN15uQ75zt5bb0Zg8yv8qke2F5tPqGjTgEqqkYYp182HAqyZLW3vBD2N_sNyAEf5vNy-Ih-KbBRddlmeklr86gHWMiHex2o8QHEvQZs2BRqv2w2_q510CcvhugKvOkQxHZLT4etW_JxVQrsELGsUQtXsGJxfO71uvZaX5Dp_BjOjrowaxH2GQHQ|Bs580lYLWJGaN-6C4_8PkD6c-MY; as_atb=1.0|MjAyNS0xMS0xNCAwODo0OTo0MQ|d1ffdc277457cd6b18e274cf1dc630ccd19b5084; s_sq=%5B%5BB%5D%5D; shld_bt_m=d7Uuu5iaGPMsaTmi8B1wHQ|1763146255|HIYvZzAZ5OEurHr4SwZRDQ|UcbiEOBsatb2uVubeuRZjiC0PUw",
            "dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_uct=0; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_pcts=a2Azn029-OZkf_klTGFrNknn9KrU5gAf5GJq2d_lnuA2KOkYvtR:g5ma4CUuWv8lzkLnz3HXXxbJAGbM_sefsHjL5C3ZxIQWiuN:PasDGR+_8k; geo=IN; s_cc=true; as_rumid=34707933-be2b-4a9a-b8f6-a5b463b9ef86; as_gloc=a77d99c7b6d9e60f974c700ea7a023fb4312c178f8c4e2e9a696d10a2aad8628aeda61ecbead8a3c97b2a4a8106c1f447efb1d5e733f61c32cffbaad4166811a917b365e1e67750a1fe753b4bf339c1013375ebbfe0c7c2a8b803b392ff476ca; as_dc=ucp5; s_fid=5754936BC8C59D64-1EB612176CEA4551; s_vi=[CS]v1|348BAEC3CF25041F-400019027B5BF9FA[CE]; sh_spksy=.; shld_bt_ck=qm_nhIsT7tWiDog9RXoOxg|1763146179|kl_5bFRKLaHhVnEN85zwKqRywB9rloEX55KPcUWJOqFGSkWF9h4m8J8j_TiEiYilPreGt6H1Bt_oBy0xG4HuFXsmV53Rsm41qxpka38mD01k_clqEotPVk93ZNSAgnmAgscsC1JPp7sSoSQb7ApzvonAXmF2c8jVN15uQ75zt5bb0Zg8yv8qke2F5tPqGjTgEqqkYYp182HAqyZLW3vBD2N_sNyAEf5vNy-Ih-KbBRddlmeklr86gHWMiHex2o8QHEvQZs2BRqv2w2_q510CcvhugKvOkQxHZLT4etW_JxVQrsELGsUQtXsGJxfO71uvZaX5Dp_BjOjrowaxH2GQHQ|Bs580lYLWJGaN-6C4_8PkD6c-MY; as_atb=1.0|MjAyNS0xMS0xNCAwODo0OTo0MQ|d1ffdc277457cd6b18e274cf1dc630ccd19b5084; s_sq=%5B%5BB%5D%5D; shld_bt_m=d7Uuu5iaGPMsaTmi8B1wHQ|1763146318|PyA6z4LdNEFZc3LKQ19zVw|TcIsK-rVRK6S__Dl4_b-Lt7ZeZk",
            "dssid2=cd7544b4-0f0e-4986-9ac9-facae976fea5; dssf=1; as_uct=0; as_sfa=Mnxpbnxpbnx8ZW5fSU58Y29uc3VtZXJ8aW50ZXJuZXR8MHwwfDE; as_pcts=a2Azn029-OZkf_klTGFrNknn9KrU5gAf5GJq2d_lnuA2KOkYvtR:g5ma4CUuWv8lzkLnz3HXXxbJAGbM_sefsHjL5C3ZxIQWiuN:PasDGR+_8k; geo=IN; s_cc=true; as_rumid=34707933-be2b-4a9a-b8f6-a5b463b9ef86; as_gloc=a77d99c7b6d9e60f974c700ea7a023fb4312c178f8c4e2e9a696d10a2aad8628aeda61ecbead8a3c97b2a4a8106c1f447efb1d5e733f61c32cffbaad4166811a917b365e1e67750a1fe753b4bf339c1013375ebbfe0c7c2a8b803b392ff476ca; as_dc=ucp5; s_fid=5754936BC8C59D64-1EB612176CEA4551; s_vi=[CS]v1|348BAEC3CF25041F-400019027B5BF9FA[CE]; sh_spksy=.; shld_bt_ck=qm_nhIsT7tWiDog9RXoOxg|1763146179|kl_5bFRKLaHhVnEN85zwKqRywB9rloEX55KPcUWJOqFGSkWF9h4m8J8j_TiEiYilPreGt6H1Bt_oBy0xG4HuFXsmV53Rsm41qxpka38mD01k_clqEotPVk93ZNSAgnmAgscsC1JPp7sSoSQb7ApzvonAXmF2c8jVN15uQ75zt5bb0Zg8yv8qke2F5tPqGjTgEqqkYYp182HAqyZLW3vBD2N_sNyAEf5vNy-Ih-KbBRddlmeklr86gHWMiHex2o8QHEvQZs2BRqv2w2_q510CcvhugKvOkQxHZLT4etW_JxVQrsELGsUQtXsGJxfO71uvZaX5Dp_BjOjrowaxH2GQHQ|Bs580lYLWJGaN-6C4_8PkD6c-MY; as_atb=1.0|MjAyNS0xMS0xNCAwODo0OTo0MQ|d1ffdc277457cd6b18e274cf1dc630ccd19b5084; s_sq=%5B%5BB%5D%5D; shld_bt_m=d7Uuu5iaGPMsaTmi8B1wHQ|1763146331|tucv33eVQBd-Ozr5PavurQ|nNKzFvBpIMM49gnr7Kbqnmhc6wM"
            // Add more full cookie strings
    );

    private static String getRandomCookie() {
        Random random = new Random();
        return COOKIE_POOL.get(random.nextInt(COOKIE_POOL.size()));
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting Apple Stock Checker...");

        while (true) {
            try {
                checkStock();
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }

            TimeUnit.SECONDS.sleep(30);
        }
    }

    private static void checkStock() {
        String url = BASE_URL + "?fae=true&pl=true&mts.0=regular&mts.1=compact";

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
                .header("cookie", getRandomCookie())    // RANDOM COOKIE ADDED HERE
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
            sendErrorTelegram(response.getStatusCode());
            throw new RuntimeException("Non-200 response");
        }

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

    private static void sendErrorTelegram(int statusCode) {
        String message = "❌ <b>Stock Checker Error</b>\nApple API returned status <b>" + statusCode + "</b>";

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

        System.out.println("⚠️ Sent error alert to Telegram");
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

                System.out.println("Sent alert to chatId: " + chatId);
            }

            System.out.println("Telegram alert sent for " + productTitle);

        } catch (Exception e) {
            System.err.println("Failed to send Telegram message: " + e.getMessage());
        }
    }
}