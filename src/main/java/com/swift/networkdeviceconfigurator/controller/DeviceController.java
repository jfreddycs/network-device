package com.swift.networkdeviceconfigurator.controller;

import com.swift.networkdeviceconfigurator.model.Device;
import com.swift.networkdeviceconfigurator.model.NetworkType;
import com.swift.networkdeviceconfigurator.service.DeviceService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("device")) {
            model.addAttribute("device", new Device());
        }

        model.addAttribute("networkTypes", NetworkType.values());
        model.addAttribute("deviceCount", deviceService.getAllDevices().size());
        model.addAttribute("maxDevices", 4);

        return "configure";
    }

    @PostMapping("/register")
    public String registerDevice(@ModelAttribute Device device,
                                 RedirectAttributes redirectAttributes) {
        try {
            Device registeredDevice = deviceService.registerDevice(device);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Device " + registeredDevice.getDeviceName() + " registered successfully!");
            return "redirect:/devices/success";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("device", device);
            return "redirect:/devices/register";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("device", device);
            return "redirect:/devices/register";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "An unexpected error occurred: " + e.getMessage());
            redirectAttributes.addFlashAttribute("device", device);
            return "redirect:/devices/register";
        }
    }

    @GetMapping("/list")
    public String listDevices(Model model) {
        model.addAttribute("devices", deviceService.getAllDevices());
        model.addAttribute("deviceCount", deviceService.getAllDevices().size());
        return "devices";
    }

    @GetMapping("/logs")
    public String showLogs(Model model) {
        model.addAttribute("logs", deviceService.getLogs());
        return "logs";
    }

    @PostMapping("/logs/clear")
    public String clearLogs(RedirectAttributes redirectAttributes) {
        deviceService.clearLogs();
        redirectAttributes.addFlashAttribute("successMessage", "Logs cleared successfully!");
        return "redirect:/devices/logs";
    }

    @GetMapping("/success")
    public String showSuccessPage(Model model) {
        if (!model.containsAttribute("successMessage")) {
            return "redirect:/devices/register";
        }
        return "success";
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("deviceCount", deviceService.getAllDevices().size());
        model.addAttribute("maxDevices", 4);
        return "index";
    }

    @GetMapping("/api/devices")
    @ResponseBody
    public List<Device> getDevicesApi() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/api/logs")
    @ResponseBody
    public List<String> getLogsApi() {
        return deviceService.getLogs();
    }
}