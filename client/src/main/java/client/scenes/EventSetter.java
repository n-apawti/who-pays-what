package client.scenes;

import commons.Event;

public interface EventSetter {
    /**
     * Set the event
     * @param eventName
     */
    void setEvent(Event eventName);
    /**
     * Set the event code
     * @param eventCode
     */
    void setEventCode(String eventCode);
    /**
     * Set the event name
     * @param eventName
     */
    void setEventName(String eventName);
}
