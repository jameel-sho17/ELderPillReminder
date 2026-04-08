package com.elsderremapp.remiapp.service;


import com.elsderremapp.remiapp.dto.OcrMedicineResponseDTO;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class OcrService {
    @Value("${ocr.space.api.key}")
    private String apiKey;


    public OcrMedicineResponseDTO extractMedicine(
            MultipartFile file
    ) throws Exception {

        URL url = new URL(
                "https://api.ocr.space/parse/image"
        );

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");

        connection.setDoOutput(true);

        connection.setRequestProperty(
                "apikey",
                apiKey
        );


        String boundary =
                Long.toHexString(
                        System.currentTimeMillis()
                );

        connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary="
                        + boundary
        );


        OutputStream outputStream =
                connection.getOutputStream();

        PrintWriter writer =
                new PrintWriter(
                        new OutputStreamWriter(
                                outputStream,
                                "UTF-8"
                        ),
                        true
                );


        writer.append("--")
                .append(boundary)
                .append("\r\n");

        writer.append(
                "Content-Disposition: form-data; name=\"file\"; filename=\""
                        + file.getOriginalFilename()
                        + "\"\r\n"
        );

        writer.append(
                "Content-Type: application/octet-stream\r\n\r\n"
        );

        writer.flush();


        file.getInputStream()
                .transferTo(outputStream);

        outputStream.flush();


        writer.append("\r\n").flush();

        writer.append("--")
                .append(boundary)
                .append("--")
                .append("\r\n");

        writer.close();


        Scanner scanner =
                new Scanner(
                        connection.getInputStream()
                );

        String response =
                scanner.useDelimiter("\\A")
                        .next();

        scanner.close();


        JSONObject json =
                new JSONObject(response);

        String parsedText =
                json.getJSONArray("ParsedResults")
                        .getJSONObject(0)
                        .getString("ParsedText");


        return extractMedicineDetails(parsedText);
    }



    private OcrMedicineResponseDTO extractMedicineDetails(
            String text
    ) {

        /*
         Matches formats like:

         Crocin 500 mg
         Dolo 650 mg
         Insulin 10 ml
         VitaminD3 60K
         */


        Pattern namePattern = Pattern.compile("(?i)\\b([A-Za-z]{3,})\\b");
        Pattern dosagePattern = Pattern.compile("(?i)(\\d+\\s*(mg|ml|mcg|g|IU|units))");

        Matcher nameMatcher = namePattern.matcher(text);
        Matcher dosageMatcher = dosagePattern.matcher(text);

        String medicineName = null;
        String dosage = null;


/*
Detect medicine name first
*/

        while (nameMatcher.find()) {

            String word = nameMatcher.group(1);

            if (!word.equalsIgnoreCase("tablet")
                    && !word.equalsIgnoreCase("tablets")
                    && !word.equalsIgnoreCase("capsule")
                    && !word.equalsIgnoreCase("capsules")
                    && !word.equalsIgnoreCase("ip")
                    && !word.equalsIgnoreCase("cipla")) {

                medicineName = word;
                break;
            }
        }


/*
Detect dosage separately
*/

        if (dosageMatcher.find()) {

            dosage = dosageMatcher.group(1);

        }


/*
Return result
*/

        if (medicineName != null && dosage != null) {

            return OcrMedicineResponseDTO.builder()
                    .medicineName(medicineName)
                    .dosage(dosage)
                    .build();
        }


        return OcrMedicineResponseDTO.builder()
                .medicineName("Not detected")
                .dosage("Not detected")
                .build();

}
}