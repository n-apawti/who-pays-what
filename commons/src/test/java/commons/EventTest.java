package commons;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EventTest {
    @RepeatedTest(10)
    void generateCodeTest(){
        String code = Event.randomCode();
        System.out.println(code);
        assertFalse(code.chars()
                .anyMatch(x -> ((x < '0' || x > 'Z')
                        || (x > '9' && x < 'A'))));
    }
}
