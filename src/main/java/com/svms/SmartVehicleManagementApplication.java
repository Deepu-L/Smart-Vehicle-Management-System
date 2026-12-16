package com.svms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class SmartVehicleManagementApplication {

    public static void main(String[] args) {
        if (System.getenv("RENDER") == null && System.getenv("CI") == null) {
            stopPreviousInstanceIfRunning();
        }
        SpringApplication.run(SmartVehicleManagementApplication.class, args);
    }

    private static void stopPreviousInstanceIfRunning() {
        long currentPid = ProcessHandle.current().pid();
        ProcessHandle.allProcesses()
                .filter(ph -> ph.pid() != currentPid)
                .filter(ph -> ph.info().commandLine()
                        .map(cmd -> cmd.contains("com.svms.SmartVehicleManagementApplication"))
                        .orElse(false))
                .forEach(ph -> {
                    ph.destroy();
                    try {
                        ph.onExit().get(2, TimeUnit.SECONDS);
                    } catch (Exception ignored) {
                        ph.destroyForcibly();
                    }
                });
    }
}
