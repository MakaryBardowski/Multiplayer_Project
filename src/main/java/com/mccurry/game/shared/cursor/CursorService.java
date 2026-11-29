package com.mccurry.game.shared.cursor;

import com.mccurry.pixelui.cursor.CursorManagement;

public class CursorService {
    public static void cursorEnabled(boolean enabled){
        CursorManagement.setEnabled(enabled);
    }
}
