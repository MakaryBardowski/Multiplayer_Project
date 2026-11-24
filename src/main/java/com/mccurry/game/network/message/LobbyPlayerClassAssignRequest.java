package com.mccurry.game.network.message;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Serializable
@Getter
public class LobbyPlayerClassAssignRequest extends AbstractMessage {
    private int classIndex;

    public LobbyPlayerClassAssignRequest(int classIndex){
        super(true);
        this.classIndex = classIndex;
    }
}
