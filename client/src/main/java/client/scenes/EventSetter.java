package client.scenes;

import commons.Event;

public interface EventSetter {
    void setEvent(Event eventName);
    void setEventCode(String eventCode);
    void setEventName(String eventName);
}
