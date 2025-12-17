package com.swift.networkdeviceconfigurator.model;

public enum NetworkType {
    IPV4("IPv4"),
    IPV6("IPv6"),
    PPPOE("PPPoE"),
    DHCP("DHCP");

    private final String displayName;

    NetworkType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}