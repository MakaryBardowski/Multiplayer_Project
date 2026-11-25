package com.mccurry.game.menu.lobby;

import com.jme3.math.Vector3f;

public class LobbyUtil {

    public static Vector3f getViewmodelLobbyPosition(int playerIndex) {
        switch (playerIndex) {
            case 0 -> {
                return new Vector3f(0,0,0);
            }
            case 1 -> {
                return new Vector3f(-2,0,1);

            }
            case 2 -> {
                return new Vector3f(1,0,1);

            }
            case 3 -> {
                return new Vector3f(4,0,1);

            }
            default -> {
                throw new IllegalStateException("No position determinable for player index " + playerIndex);
            }
        }
    }
}
