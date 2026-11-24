package com.mccurry.game.network.message;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Serializable
@Getter
public class LobbyPlayerClassAssigned extends AbstractMessage {
    private int classIndex;
    private int indexInLobby;
    public LobbyPlayerClassAssigned(int classIndex, int indexInLobby) {
        super(true);
        this.classIndex = classIndex;
        this.indexInLobby = indexInLobby;
    }
}
