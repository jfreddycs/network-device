package com.swift.networkdeviceconfigurator.service;

import com.swift.networkdeviceconfigurator.model.Device;
import com.swift.networkdeviceconfigurator.util.IpValidator;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class NetworkValidationService {

    public List<String> validateDeviceConfiguration(Device device) {
        List<String> errors = new ArrayList<>();

        // Validate based on network type
        switch (device.getNetworkType()) {
            case IPV4:
                validateIPv4Config(device, errors);
                break;
            case IPV6:
                validateIPv6Config(device, errors);
                break;
            case PPPOE:
                validatePppoeConfig(device, errors);
                break;
            case DHCP:
                validateDhcpConfig(device, errors);
                break;
        }

        // Validate management IP
        if (!IpValidator.isValidIPv4(device.getManagementIp())) {
            errors.add("Invalid management IP address");
        }

        return errors;
    }

    private void validateIPv4Config(Device device, List<String> errors) {
        String ip = device.getNetworkConfig().getIpAddress();
        String subnet = device.getNetworkConfig().getSubnetMask();
        String gateway = device.getNetworkConfig().getGateway();
        String dns1 = device.getNetworkConfig().getDns1();

        if (!IpValidator.isValidIPv4(ip)) {
            errors.add("Invalid IPv4 address");
        }

        if (!IpValidator.isValidSubnetMask(subnet)) {
            errors.add("Invalid subnet mask");
        }

        if (!IpValidator.isValidIPv4(gateway)) {
            errors.add("Invalid gateway address");
        }

        if (!IpValidator.isInSameNetwork(ip, subnet, gateway)) {
            errors.add("IP address and gateway are not in the same network");
        }

        if (dns1 != null && !dns1.isEmpty() && !IpValidator.isValidIPv4(dns1)) {
            errors.add("Invalid primary DNS address");
        }

        String dns2 = device.getNetworkConfig().getDns2();
        if (dns2 != null && !dns2.isEmpty() && !IpValidator.isValidIPv4(dns2)) {
            errors.add("Invalid secondary DNS address");
        }
    }

    private void validateIPv6Config(Device device, List<String> errors) {
        String ipv6 = device.getNetworkConfig().getIpv6Address();
        Integer prefix = device.getNetworkConfig().getPrefixLength();
        String gateway = device.getNetworkConfig().getIpv6Gateway();

        if (!IpValidator.isValidIPv6(ipv6)) {
            errors.add("Invalid IPv6 address");
        }

        if (!IpValidator.isValidIPv6Prefix(ipv6, prefix)) {
            errors.add("Invalid IPv6 prefix length");
        }

        if (gateway != null && !gateway.isEmpty() && !IpValidator.isValidIPv6(gateway)) {
            errors.add("Invalid IPv6 gateway address");
        }
    }

    private void validatePppoeConfig(Device device, List<String> errors) {
        String username = device.getNetworkConfig().getUsername();
        String password = device.getNetworkConfig().getPassword();

        if (username == null || username.trim().isEmpty()) {
            errors.add("PPPoE username is required");
        }

        if (password == null || password.trim().isEmpty()) {
            errors.add("PPPoE password is required");
        }

        if (password != null && password.length() < 6) {
            errors.add("PPPoE password must be at least 6 characters");
        }
    }

    private void validateDhcpConfig(Device device, List<String> errors) {
        // DHCP doesn't require specific IP configuration validation
        // Just ensure management IP is valid
        if (!IpValidator.isValidIPv4(device.getManagementIp())) {
            errors.add("Invalid management IP address for DHCP configuration");
        }
    }
}
