package com.swift.networkdeviceconfigurator.util;

import org.apache.commons.validator.routines.InetAddressValidator;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

public class IpValidator {
    private static final InetAddressValidator validator = InetAddressValidator.getInstance();
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );
    private static final Pattern IPV6_PATTERN = Pattern.compile(
            "^(?:[0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$"
    );

    public static boolean isValidIPv4(String ip) {
        if (ip == null) return false;
        return IPV4_PATTERN.matcher(ip).matches() && validator.isValidInet4Address(ip);
    }

    public static boolean isValidIPv6(String ip) {
        if (ip == null) return false;
        return IPV6_PATTERN.matcher(ip).matches() && validator.isValidInet6Address(ip);
    }

    public static boolean isValidSubnetMask(String subnet) {
        if (!isValidIPv4(subnet)) return false;

        String[] octets = subnet.split("\\.");
        int mask = 0;

        for (String octet : octets) {
            mask = (mask << 8) | Integer.parseInt(octet);
        }

        // Check if mask is contiguous 1s followed by 0s
        int inverted = ~mask & 0xFFFFFFFF;
        return (inverted & (inverted + 1)) == 0;
    }

    public static boolean isInSameNetwork(String ip, String subnet, String gateway) {
        try {
            if (!isValidIPv4(ip) || !isValidIPv4(subnet) || !isValidIPv4(gateway)) {
                return false;
            }

            byte[] ipBytes = InetAddress.getByName(ip).getAddress();
            byte[] subnetBytes = InetAddress.getByName(subnet).getAddress();
            byte[] gatewayBytes = InetAddress.getByName(gateway).getAddress();

            // Calculate network addresses
            byte[] ipNetwork = new byte[4];
            byte[] gatewayNetwork = new byte[4];

            for (int i = 0; i < 4; i++) {
                ipNetwork[i] = (byte) (ipBytes[i] & subnetBytes[i]);
                gatewayNetwork[i] = (byte) (gatewayBytes[i] & subnetBytes[i]);
            }

            // Compare network addresses
            for (int i = 0; i < 4; i++) {
                if (ipNetwork[i] != gatewayNetwork[i]) {
                    return false;
                }
            }

            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public static boolean isValidIPv6Prefix(String ipv6, int prefix) {
        if (!isValidIPv6(ipv6) || prefix < 0 || prefix > 128) {
            return false;
        }
        return true;
    }
}
