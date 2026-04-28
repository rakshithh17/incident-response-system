package com.project.recoveryservice;

import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@RestController
@RequestMapping("/recovery")
public class RecoveryController {

   @PostMapping("/restart")
public String restartService(@RequestParam String container) {
    try {
        System.out.println(" Restarting container: " + container);

        ProcessBuilder processBuilder = new ProcessBuilder("docker", "restart", container);
        Process process = processBuilder.start();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()));

        String line;
        StringBuilder output = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            output.append(line);
        }

        return "Restarted: " + output;

    } catch (Exception e) {
        return "Error: " + e.getMessage();
    }
}
}