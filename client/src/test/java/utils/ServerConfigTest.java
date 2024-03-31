package utils;

import client.utils.ServerConfig;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ServerConfigTest {

    @Test
    public void testServerExistWhenServerReturnsSuccess() throws IOException {
        // Arrange
        String urlString = "example.com";
        HttpURLConnection mockConnection = mock(HttpURLConnection.class);
        when(mockConnection.getResponseCode()).thenReturn(200);

        URL mockUrl = mock(URL.class);
        when(mockUrl.openConnection()).thenReturn(mockConnection);

        // Act
        ServerConfig serverConfig = new ServerConfig();
        boolean result = serverConfig.serverExist(urlString);

        // Assert
        assertTrue(result);
    }



    @Test
    public void testServerExistWhenIOExceptionThrown() throws IOException {
        // Arrange
        String urlString = "dkskdnkd.com";
        URL mockUrl = mock(URL.class);
        when(mockUrl.openConnection()).thenThrow(IOException.class);

        // Act
        ServerConfig serverConfig = new ServerConfig();
        boolean result = serverConfig.serverExist(urlString);

        // Assert
        assertFalse(result);
    }
}