package com.swift.networkdeviceconfigurator.service;

import com.swift.networkdeviceconfigurator.model.Device;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DeviceService {
    private static final Logger logger = LoggerFactory.getLogger(DeviceService.class);

    private final Map<String, Device> devices = new ConcurrentHashMap<>();
    private final List<String> logs = new CopyOnWriteArrayList<>();

    @Autowired
    private NetworkValidationService validationService;

    @Autowired
    private XmlGeneratorService xmlGeneratorService;

    @PostConstruct
    public void init() {
        addLog("System initialized. Ready to configure devices.");
    }

    public Device registerDevice(Device device) {
        // Validate configuration
        List<String> errors = validationService.validateDeviceConfiguration(device);

        if (!errors.isEmpty()) {
            addLog("Validation failed for device " + device.getDeviceName() + ": " + errors);
            throw new IllegalArgumentException("Validation failed: " + String.join(", ", errors));
        }

        // Check if we already have 4 devices
        if (devices.size() >= 4) {
            addLog("Cannot register more than 4 devices. Maximum limit reached.");
            throw new IllegalStateException("Maximum device limit (4) reached");
        }

        // Add device
        devices.put(device.getId(), device);
        device.setStatus("REGISTERED");

        addLog("Device registered successfully: " + device.getDeviceName() +
                " (MAC: " + device.getMacAddress() + ")");

        try {
            // Generate XML configuration
            String xmlFilePath = xmlGeneratorService.generateXmlFile(device);
            device.setStatus("XML_GENERATED");
            addLog("XML configuration generated for device: " + device.getDeviceName());

            // Send configuration to device asynchronously
            xmlGeneratorService.sendToDevice(device, xmlFilePath);
            addLog("Configuration sending started for device: " + device.getDeviceName());

        } catch (Exception e) {
            logger.error("Error processing device configuration", e);
            device.setStatus("ERROR");
            addLog("Error processing device " + device.getDeviceName() + ": " + e.getMessage());
        }

        return device;
    }

    public List<Device> getAllDevices() {
        return new ArrayList<>(devices.values());
    }

    public Device getDeviceById(String id) {
        return devices.get(id);
    }

    public boolean deleteDevice(String id) {
        Device removed = devices.remove(id);
        if (removed != null) {
            addLog("Device removed: " + removed.getDeviceName());
            return true;
        }
        return false;
    }

    public void addLog(String message) {
        String timestamp = java.time.LocalDateTime.now().toString();
        logs.add("[" + timestamp + "] " + message);
        logger.info(message);

        // Keep only last 1000 logs
        if (logs.size() > 1000) {
            logs.remove(0);
        }
    }

    public List<String> getLogs() {
        return new ArrayList<>(logs);
    }

    public void clearLogs() {
        logs.clear();
        addLog("Logs cleared by user");
    }

    @Scheduled(cron = "0 0 2 * * ?") // Run daily at 2 AM
    public void cleanupOldConfigurations() {
        try {
            xmlGeneratorService.cleanupOldFiles(30); // Keep files for 30 days
            addLog("Scheduled cleanup completed");
        } catch (Exception e) {
            logger.error("Error during scheduled cleanup", e);
            addLog("Error during scheduled cleanup: " + e.getMessage());
        }
    }
}