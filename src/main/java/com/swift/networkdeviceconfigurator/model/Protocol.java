package com.swift.networkdeviceconfigurator.model;

public enum Protocol {
    FTP("FTP"),
    SCP("SCP"),
    SFTP("SFTP"),
    HTTP("HTTP");

    private final String displayName;

    Protocol(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
