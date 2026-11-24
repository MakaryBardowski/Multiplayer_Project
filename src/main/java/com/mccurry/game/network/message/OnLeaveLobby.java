package com.mccurry.game.network.message;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@Serializable
@Getter
public class OnLeaveLobby extends AbstractMessage {
    private int indexInLobby;

    public OnLeaveLobby(int indexInLobby) {
        super(true);
        this.indexInLobby = indexInLobby;
    }
}
