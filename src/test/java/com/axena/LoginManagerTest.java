package com.axena;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockito.ArgumentCaptor;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginManagerTest {

    private static final String LOGIN = "Enter your password";
    private static final String REGISTER = "Choose a password";
    private static final String CONFIRM = "Confirm your password";

    private ServerMock server;
    private PlayerMock player;
    private OpeNLoginBridge bridge;
    private PasswordScreens screens;
    private UpdateCheck updates;
    private LoginManager manager;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        player = server.addPlayer();
        bridge = mock(OpeNLoginBridge.class);
        screens = mock(PasswordScreens.class);
        updates = mock(UpdateCheck.class);
        manager = new LoginManager(MockBukkit.createMockPlugin(), bridge, screens, updates);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void join() {
        manager.openAfterJoin(player);
        server.getScheduler().performTicks(20);
    }

    /** Types into the newest screen with this title. */
    @SuppressWarnings("unchecked")
    private void type(String title, String text) {
        ArgumentCaptor<Consumer<String>> submit = ArgumentCaptor.forClass(Consumer.class);
        verify(screens, atLeastOnce()).show(eq(player), eq(title), anyString(), submit.capture());
        submit.getValue().accept(text);
    }

    @Test
    void registeredPlayersLogIn() {
        when(bridge.isRegistered(player)).thenReturn(true);
        join();
        type(LOGIN, "secret");
        verify(bridge).login(player, "secret");
    }

    @Test
    void newPlayersRegister() {
        join();
        type(REGISTER, "secret");
        type(CONFIRM, "secret");
        verify(bridge).register(player, "secret");
    }

    @Test
    void differentPasswordsAreAskedForAgain() {
        join();
        type(REGISTER, "secret");
        type(CONFIRM, "different");
        verify(bridge, never()).register(any(), anyString());
        verify(screens, times(2)).show(eq(player), eq(REGISTER), anyString(), any());
    }

    @Test
    void asksAgainWhenThePasswordIsRefused() {
        join();
        type(REGISTER, "abc");
        type(CONFIRM, "abc");
        server.getScheduler().performTicks(40);
        verify(screens, times(2)).show(eq(player), eq(REGISTER), anyString(), any());
    }

    @Test
    void loggedInPlayersSeeNoScreen() {
        when(bridge.isAuthenticated(player)).thenReturn(true);
        join();
        verify(screens, never()).show(any(), anyString(), anyString(), any());
        verify(updates).tell(player);
    }

    @Test
    void updatesAreNotMentionedBeforeLoggingIn() {
        join();
        verify(updates, never()).tell(any());
    }

    @Test
    void waitsForOpeNLoginToBeSetUp() {
        when(bridge.isAwaitingSetup()).thenReturn(true);
        join();
        verify(screens, never()).show(any(), anyString(), anyString(), any());
    }
}
