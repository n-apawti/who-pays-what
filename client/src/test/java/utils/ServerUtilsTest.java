package utils;

import client.utils.ServerUtils;
import commons.Event;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
public class ServerUtilsTest {

    private Client mockClient;
    private WebTarget mockWebTarget;
    private Invocation.Builder mockBuilder;
    private Response mockResponse;
    private ServerUtils serverUtils;


   @BeforeEach
    public void setUp() {
        //mockClient = mock(Client.class);
       mockClient = mock(Client.class);
        mockWebTarget = mock(WebTarget.class);
        mockBuilder = mock(Invocation.Builder.class);
        mockResponse = mock(Response.class);
        serverUtils = new ServerUtils(mockClient);

        when(mockClient.target(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.path(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.request(MediaType.APPLICATION_JSON)).thenReturn(mockBuilder);
        when(mockBuilder.accept(MediaType.APPLICATION_JSON)).thenReturn(mockBuilder);
    }
    @Test
    public void testGetEvents() {
        List<Event> expectedEvents = List.of(new Event("Event 1"), new Event("Event 2"), new Event("Event 3"));
        when(mockWebTarget
                .path(anyString())
                .request(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Event>>() {}))
                .thenReturn(expectedEvents);

        List<Event> actualEvents = serverUtils.getEvents();

        Assertions.assertEquals(expectedEvents, actualEvents);
    }




}
