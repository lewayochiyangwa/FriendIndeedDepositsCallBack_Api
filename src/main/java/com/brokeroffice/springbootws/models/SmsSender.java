package com.brokeroffice.springbootws.models;


import okhttp3.*;
import org.json.JSONObject;

import java.io.IOException;

public class SmsSender {

    public static String formatPhoneNumber(String phoneNumber) {
        // Remove leading '+' if it exists
        if (phoneNumber.startsWith("+")) {
            phoneNumber = phoneNumber.substring(1);
        }

        // Check if the number starts with '0' and replace it with '263'
        if (phoneNumber.startsWith("0")) {
            phoneNumber = "263" + phoneNumber.substring(1);
        } else if (!phoneNumber.startsWith("263")) {
            // If it doesn't start with '263', add it
            phoneNumber = "263" + phoneNumber;
        }

        return phoneNumber;
    }

    public static void smsTemplatesSender(String recipientPhoneNumber,String smsType,String val1, String  val2) throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        MediaType mediaType = MediaType.parse("application/json");

        String recipientPhoneNumber2 = formatPhoneNumber(recipientPhoneNumber);

        System.out.println("Recipient Phone Number: "+recipientPhoneNumber2);

        JSONObject json = new JSONObject();


        if(SmsType.OTP.toString().equals(smsType)){

            // Add the "uuid" field
            json.put("uuid", "c1ef9b5f-27e5-4945-ad69-bc466c528311");

            // Create the nested "data" JSON object
            JSONObject data = new JSONObject();
            data.put("{Otp}", val1);

            // Add the "data" field to the parent JSON object
            json.put("data", data);

            // Add the "to" field
            json.put("to", recipientPhoneNumber);


        }else if(SmsType.POINTS.toString().equals(smsType)){
            json.put("uuid", "adb1c673-f4be-4816-ba1b-1f4436a54267");

            // Create the nested "data" JSON object
            JSONObject data = new JSONObject();
            data.put("{Amount}",val1);
            data.put("{Points}", val2);

            // Add the "data" field to the parent JSON object
            json.put("data", data);

            // Add the "to" field
            json.put("to", recipientPhoneNumber);

        }else if(SmsType.WIN.toString().equals(smsType)){
            String gameId = val2.substring(0, 4);
            json.put("uuid", "e83a84d3-b9bb-4679-a2b0-b28f1b7edc79");

            // Create the nested "data" JSON object
            JSONObject data = new JSONObject();
            data.put("{Amount}",val1);
            data.put("{GameId}",gameId);

            // Add the "data" field to the parent JSON object
            json.put("data", data);

            // Add the "to" field
            json.put("to", recipientPhoneNumber);

        }else if(SmsType.LOSS.toString().equals(smsType)){
            String gameId = val2.substring(0, 4);
            json.put("uuid", "9f0925de-5a9a-49ce-81ab-2a566b1e8518");

            // Create the nested "data" JSON object
            JSONObject data = new JSONObject();
            data.put("{Amount}",val1);
            data.put("{GameId}",gameId);

            // Add the "data" field to the parent JSON object
            json.put("data", data);

            // Add the "to" field
            json.put("to", recipientPhoneNumber);

        }

        RequestBody body = RequestBody.create(mediaType, json.toString());
        Request request = new Request.Builder()
                .url("https://templated.smsx.app/api/v1/sms/send")
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer 5|ZIsdfX2CYDckubyVmbKWCutnPfJhISizqX5EqVh8 ") // Replace with your token
                .build();
        Response response = client.newCall(request).execute();
        int x=9;
    }

    public static void smsSender(String message, String recipientPhoneNumber) throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        MediaType mediaType = MediaType.parse("application/json");

       String recipientPhoneNumber2 = formatPhoneNumber(recipientPhoneNumber);

       System.out.println("Recipient Phone Number: "+recipientPhoneNumber2);

        // Create the JSON dynamically
        JSONObject json = new JSONObject();
        json.put("recipient",recipientPhoneNumber2);
        json.put("sender_id", "263783065525");
        json.put("type", "plain");
        json.put("message",message);

        RequestBody body = RequestBody.create(mediaType, json.toString());
        Request request = new Request.Builder()
                .url("https://portal.smsx.app/api/v3/sms/send")
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer 5|ZIsdfX2CYDckubyVmbKWCutnPfJhISizqX5EqVh8 ") // Replace with your token
                .build();
        Response response = client.newCall(request).execute();
    }
}
