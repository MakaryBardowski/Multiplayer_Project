package com.mccurry.game.network.message;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@NoArgsConstructor
@Serializable
@Getter
public class OnJoinLobby extends AbstractMessage {
    private int hostClassIndex;
    private Map<Integer, Integer> lobbyIndex2classIndex;

    public OnJoinLobby(int hostClassIndex, Map<Integer, Integer> lobbyIndex2classIndex) {
        super(true);
        this.hostClassIndex = hostClassIndex;
        this.lobbyIndex2classIndex = lobbyIndex2classIndex;
    }
}
