package app.novyra.moroor;

public final class Palette {
    private Palette(){}
    public static final int BG_OUT = 0xFFFBFAF7;
    public static final int BG_BOARD = 0xFFF7F4EC;
    public static final int BOARD_EDGE = 0xFFE3DFD5;
    public static final int BUILDING = 0xFFE5E0D2;
    public static final int BUILDING_EDGE = 0xFFCFC8B7;
    public static final int ISLAND = 0xFFDCE8D4;
    public static final int ISLAND_EDGE = 0xFFC3D6B7;
    public static final int ONEWAY = 0xFFE0D9C8;
    public static final int ONEWAY_MARK = 0xFF9E9583;
    public static final int TEXT = 0xFF33363B;
    public static final int TEXT_DIM = 0xFF7A7F87;
    public static final int INK = 0xFF23272B;
    public static final int CRASH = 0xFFE24B3A;

    public static final int[] CARS = {
        0xFFE2533F, 0xFF2F6FD0, 0xFF2FA05A, 0xFF8E4EC6, 0xFFE08A1E, 0xFFC9407A
    };
    public static int car(int i){ return CARS[i % CARS.length]; }
    public static int alpha(int color,float a){
        int al=(int)(Geo.clamp(a,0f,1f)*255f);
        return (al<<24) | (color & 0x00FFFFFF);
    }
}
