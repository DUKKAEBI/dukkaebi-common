package com.ducami.contracts.user.v1;

import com.ducami.contracts.event.EventSchema;

public record UserUpdate(long userId, String nickname) implements EventSchema {

    public static final String EVENT_TYPE = "user.updated";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }

    @Override
    public int version() {
        return 1;
    }
}
