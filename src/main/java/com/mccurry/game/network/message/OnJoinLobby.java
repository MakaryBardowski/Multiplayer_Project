package com.mccurry.game.network.message;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Serializable
@Getter
public class OnJoinLobby extends AbstractMessage {
    private List<Integer> lobbyIndices;
    private List<Integer> classIndices;

    public OnJoinLobby(List<Integer> lobbyIndices, List<Integer> classIndices) {
        super(true);
        this.lobbyIndices = lobbyIndices;
        this.classIndices = classIndices;
    }
}
