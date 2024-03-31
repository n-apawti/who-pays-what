/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.scenes;

import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class MainCtrlTest {

    private MainCtrl sut;

    @BeforeEach
    public void setup() {
        sut = new MainCtrl();
    }

//    @SuppressWarnings({"unchecked", "rawtypes"})
//    @Test
//    public void initializeTest() {
//        Stage primaryStageMock = mock(Stage.class);
//        Pair startPair = mock(Pair.class);
//        Pair eventPair = mock(Pair.class);
//        Pair addExpensePair = mock(Pair.class);
//        Pair openDebtsPair = mock(Pair.class);
//        Pair contactPair = mock(Pair.class);
//        Pair adminPair = mock(Pair.class);
//        Pair adminPasswordPair = mock(Pair.class);
//        Pair invitePair = mock(Pair.class);
//        Pair userSettingsPair = mock(Pair.class);
//
//        // Call the method under test
//        sut.initialize(primaryStageMock,
//                startPair,
//                eventPair,
//                addExpensePair,
//                openDebtsPair,
//                contactPair,
//                adminPair,
//                adminPasswordPair,
//                invitePair,
//                userSettingsPair);
//
//        assertSame(9,sut.getAllScenes().size());
//        verify(primaryStageMock).show();
//    }

    @Test
    public void writeSomeTests() {
        // TODO create replacement objects and write some tests
        // sut.initialize(null, null, null);
    }

//    @Test
//    public void changeStylesheetTest() {
//        List<Scene> allScenes = new ArrayList<>();
//        Scene scene1 = mock(Scene.class);
//        Scene scene2 = mock(Scene.class);
//        allScenes.add(scene1);
//        allScenes.add(scene2);
//
//        // Set the list of scenes to the class under test
//        sut.setAllScenes(allScenes);
//
//        // Call the method to change the stylesheet
//        String newStyleSheet = "newStylesheet.css";
//        sut.changeStyleSheet(newStyleSheet);
//
//        // Verify that all scenes have their stylesheets cleared and the new stylesheet is added
//        verify(scene1.getStylesheets().clear());
//        verify(scene2.getStylesheets().clear());
//    }
}