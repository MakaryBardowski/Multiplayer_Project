package com.mccurry.game.network;

import com.jme3.network.serializing.Serializer;
import com.mccurry.game.network.message.OnJoinLobby;
import com.mccurry.game.network.message.LobbyPlayerClassAssigned;
import com.mccurry.game.network.message.LobbyPlayerClassAssignRequest;
import com.mccurry.game.network.message.OnLeaveLobby;

public class NetworkSerialization {

    public static void initializeMessageSerializers(){
        Serializer.registerClass(OnJoinLobby.class);
        Serializer.registerClass(OnLeaveLobby.class);
        Serializer.registerClass(LobbyPlayerClassAssignRequest.class);
        Serializer.registerClass(LobbyPlayerClassAssigned.class);
    }
}
