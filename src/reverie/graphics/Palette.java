package reverie.graphics;

import arc.graphics.*;

public final class Palette{
    public static final Color[] gray = {
        new Color(0x7b879cff), // 0.482, 0.529, 0.612, 1.0
        new Color(0x586080ff), // 0.345, 0.376, 0.502, 1.0
        new Color(0x3f446bff), // 0.247, 0.267, 0.420, 1.0
        new Color(0x2e2a57ff), // 0.180, 0.165, 0.341, 1.0
        new Color(0x20183dff), // 0.125, 0.094, 0.239, 1.0
    };

    private Palette(){
        throw new AssertionError();
    }
}
