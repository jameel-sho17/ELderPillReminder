package com.elsderremapp.remiapp.service;


import com.elsderremapp.remiapp.model.CaregiverLink;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.CaregiverLinkRepository;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FirebaseService {
    private final CaregiverLinkRepository caregiverLinkRepository;
    private final RestTemplate restTemplate = new RestTemplate();


    private void sendExpoNotification(
            String token,
            String title,
            String body
    ) {

        if (token == null || !token.startsWith("ExponentPushToken"))
            return;

        String expoUrl =
                "https://exp.host/--/api/v2/push/send";

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        Map<String, Object> message =
                new HashMap<>();

        message.put("to", token);
        message.put("title", title);
        message.put("body", body);
        message.put("sound", "default");

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(message, headers);

        restTemplate.postForObject(
                expoUrl,
                request,
                String.class
        );
    }

    public void notifyElder(ReminderLog reminderLog) {

        String token =
                reminderLog.getElder()
                        .getDeviceToken();

        sendExpoNotification(
                token,
                "Medicine Reminder 💊",
                "Time to take "
                        + reminderLog.getMedicine()
                        .getMedicineName()
        );
    }

    public void notifyCaregiver(ReminderLog reminderLog) {

        User elder = reminderLog.getElder();

        List<CaregiverLink> links = caregiverLinkRepository.findByElder(elder);

        for (CaregiverLink link : links) {

            String token =
                    link.getCaregiver()
                            .getDeviceToken();

            sendExpoNotification(
                    token,
                    "Missed Medicine Alert ⚠️",
                    reminderLog.getMedicine()
                            .getMedicineName()
                            + " was missed"
            );
        }
    }
}
