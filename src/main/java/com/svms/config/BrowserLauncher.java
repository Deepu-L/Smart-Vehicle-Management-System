package com.svms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.net.URI;
import java.util.Locale;

@Component
public class BrowserLauncher {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    @Value("${app.auto-open-browser:true}")
    private boolean autoOpenBrowser;

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowserOnStartup(ApplicationReadyEvent event) {
        if (!autoOpenBrowser || System.getenv("CI") != null) {
            return;
        }
        if (!(event.getApplicationContext() instanceof ServletWebServerApplicationContext webContext)) {
            return;
        }

        int port = webContext.getWebServer().getPort();
        String url = "http://localhost:" + port;
        log.info("FleetPulse is running at {}", url);

        try {
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else if (os.contains("nix") || os.contains("nux")) {
                new ProcessBuilder("xdg-open", url).start();
            } else if (!GraphicsEnvironment.isHeadless() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ex) {
            log.debug("Could not auto-open browser for {}: {}", url, ex.getMessage());
        }
    }
}
