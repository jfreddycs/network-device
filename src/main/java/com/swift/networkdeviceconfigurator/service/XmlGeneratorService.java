package com.swift.networkdeviceconfigurator.service;

import com.swift.networkdeviceconfigurator.model.Device;
import com.swift.networkdeviceconfigurator.util.JuniperXmlBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class XmlGeneratorService {
    private static final Logger logger = LoggerFactory.getLogger(XmlGeneratorService.class);

    @Value("${xml.output.directory:./generated-configs}")
    private String outputDirectory;

    public String generateXmlFile(Device device) throws Exception {
        logger.info("Generating XML configuration for device: {}", device.getMacAddress());

        // Create XML content
        String xmlContent = JuniperXmlBuilder.buildConfigurationXml(device);

        // Create filename with MAC address
        String fileName = device.getMacAddress().replace(":", "-") + ".xml";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        fileName = fileName.replace(".xml", "_" + timestamp + ".xml");

        // Ensure output directory exists
        Path outputPath = Paths.get(outputDirectory);
        if (!Files.exists(outputPath)) {
            Files.createDirectories(outputPath);
        }

        // Write XML to file
        Path filePath = outputPath.resolve(fileName);
        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            writer.write(xmlContent);
            logger.info("XML file generated successfully: {}", filePath.toString());
        }

        return filePath.toString();
    }

    @Async
    public void sendToDevice(Device device, String xmlFilePath) {
        logger.info("Starting to send configuration to device: {}", device.getManagementIp());

        try {
            // Simulate file transfer to Juniper device
            // In production, this would use FTP, SCP, or NETCONF
            Thread.sleep(2000); // Simulate network delay

            boolean success = simulateFileTransfer(device, xmlFilePath);

            if (success) {
                device.setStatus("CONFIGURED");
                logger.info("Configuration successfully sent to device: {}", device.getManagementIp());
            } else {
                device.setStatus("FAILED");
                logger.error("Failed to send configuration to device: {}", device.getManagementIp());
            }

            device.setLastUpdated(LocalDateTime.now());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Interrupted while sending configuration to device", e);
            device.setStatus("FAILED");
        } catch (Exception e) {
            logger.error("Error sending configuration to device", e);
            device.setStatus("FAILED");
        }
    }

    private boolean simulateFileTransfer(Device device, String xmlFilePath) {
        // Simulate successful transfer 90% of the time
        return Math.random() < 0.9;
    }

    public String readXmlFile(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    public void cleanupOldFiles(int daysToKeep) throws IOException {
        File directory = new File(outputDirectory);
        if (!directory.exists()) return;

        long cutoffTime = System.currentTimeMillis() - (daysToKeep * 24L * 60 * 60 * 1000);

        for (File file : directory.listFiles()) {
            if (file.isFile() && file.lastModified() < cutoffTime) {
                Files.delete(file.toPath());
                logger.info("Deleted old configuration file: {}", file.getName());
            }
        }
    }
}
