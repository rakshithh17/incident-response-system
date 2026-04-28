package com.project.moniterservice;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class MoniterService {

    @Autowired
    private IncidentRepository incidentRepository;

    private Map<String, String> SERVICES = Map.of(
        "http://localhost:8081/health", "app-container",
        "http://localhost:8082/payment/health", "payment-container",
        "http://localhost:8084/inventory/health", "inventory-container"
    );

    @Scheduled(fixedRate = 5000)
    public void checkHealth() {

        RestTemplate restTemplate = new RestTemplate();

        for (Map.Entry<String, String> entry : SERVICES.entrySet()) {

            String url = entry.getKey();
            String container = entry.getValue();

            System.out.println("Checking: " + url);

            try {
                String response = restTemplate.getForObject(url, String.class);

                if ("DOWN".equalsIgnoreCase(response)) {
                    System.out.println("⚠️ DOWN: " + url);

                    // 🔥 SAVE INCIDENT
                    Incident incident = new Incident();
                    incident.setServiceName(url);
                    incident.setStatus("DOWN");
                    incident.setTimestamp(LocalDateTime.now());
                    incidentRepository.save(incident);

                    try {
                         System.out.println("Calling recovery for: " + container);

                         restTemplate.postForObject(
                         "http://localhost:8083/recovery/restart?container=" + container, null, String.class);

                        } catch (Exception ex) {
                        System.out.println(" Recovery failed: " + ex.getMessage());
                    }

                } else {
                  System.out.println(" UP: " + url);

    Incident incident = new Incident();
    incident.setServiceName(url);
    incident.setStatus("UP");
    incident.setTimestamp(LocalDateTime.now());

    incidentRepository.save(incident);
                }

            } catch (Exception e) {
                System.out.println("❌ NOT REACHABLE: " + url);

                // 🔥 SAVE INCIDENT
                Incident incident = new Incident();
                incident.setServiceName(url);
                incident.setStatus("DOWN");
                incident.setTimestamp(LocalDateTime.now());
                incidentRepository.save(incident);

                try {
                     System.out.println("Calling recovery for: " + container);

                     restTemplate.postForObject(
                     "http://localhost:8083/recovery/restart?container=" + container,null,String.class);

                    } catch (Exception ex) {        
                    System.out.println(" Recovery failed: " + ex.getMessage());
                }
            }
        }
    }
}