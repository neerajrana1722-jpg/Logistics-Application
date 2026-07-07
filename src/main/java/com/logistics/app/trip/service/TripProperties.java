package com.logistics.app.trip.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.trip")
public class TripProperties {

    private boolean requirePodToClose = true;

    public boolean isRequirePodToClose() {
        return requirePodToClose;
    }

    public void setRequirePodToClose(boolean requirePodToClose) {
        this.requirePodToClose = requirePodToClose;
    }
}
