package com.swift.networkdeviceconfigurator.model;

import jakarta.validation.constraints.NotBlank;

public class NetworkConfig {
    @NotBlank(message = "IP address is required")
    private String ipAddress;

    private String subnetMask;
    private String gateway;
    private String dns1;
    private String dns2;
    private String username; // For PPPoE
    private String password; // For PPPoE
    private Integer prefixLength; // For IPv6
    private String ipv6Address;
    private String ipv6Gateway;

    // Getters and Setters
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getSubnetMask() { return subnetMask; }
    public void setSubnetMask(String subnetMask) { this.subnetMask = subnetMask; }

    public String getGateway() { return gateway; }
    public void setGateway(String gateway) { this.gateway = gateway; }

    public String getDns1() { return dns1; }
    public void setDns1(String dns1) { this.dns1 = dns1; }

    public String getDns2() { return dns2; }
    public void setDns2(String dns2) { this.dns2 = dns2; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getPrefixLength() { return prefixLength; }
    public void setPrefixLength(Integer prefixLength) { this.prefixLength = prefixLength; }

    public String getIpv6Address() { return ipv6Address; }
    public void setIpv6Address(String ipv6Address) { this.ipv6Address = ipv6Address; }

    public String getIpv6Gateway() { return ipv6Gateway; }
    public void setIpv6Gateway(String ipv6Gateway) { this.ipv6Gateway = ipv6Gateway; }
}