package com.rimba.system;

import com.rimba.model.BurnHandledType;

public class FirefighterResponse {
    private final String message;
    private final BurnHandledType handledType;

    public FirefighterResponse(String message, BurnHandledType handledType) {
        this.message = message;
        this.handledType = handledType;
    }

    public String getMessage() {
        return message;
    }

    public BurnHandledType getHandledType() {
        return handledType;
    }
}
