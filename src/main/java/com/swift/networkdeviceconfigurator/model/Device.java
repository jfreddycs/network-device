package com.swift.networkdeviceconfigurator.model;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.UUID;

public class Device {
    private String id;

    @NotBlank(message = "Device name is required")
    private String deviceName;

    @NotBlank(message = "MAC address is required")
    @Pattern(regexp = "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$",
            message = "Invalid MAC address format")
    private String macAddress;

    @NotBlank(message = "Management IP is required")
    private String managementIp;

    private NetworkType networkType;
    private NetworkConfig networkConfig;
    private Protocol protocol;
    private LocalDateTime createdDate;
    private LocalDateTime lastUpdated;
    private String status;

    public Device() {
        this.id = UUID.randomUUID().toString();
        this.createdDate = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getMacAddress() { return macAddress; }
    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress.toUpperCase().replace("-", ":");
    }

    public String getManagementIp() { return managementIp; }
    public void setManagementIp(String managementIp) { this.managementIp = managementIp; }

    public NetworkType getNetworkType() { return networkType; }
    public void setNetworkType(NetworkType networkType) { this.networkType = networkType; }

    public NetworkConfig getNetworkConfig() { return networkConfig; }
    public void setNetworkConfig(NetworkConfig networkConfig) { this.networkConfig = networkConfig; }

    public Protocol getProtocol() { return protocol; }
    public void setProtocol(Protocol protocol) { this.protocol = protocol; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}