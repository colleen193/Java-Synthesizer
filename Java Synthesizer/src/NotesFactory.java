public final class NotesFactory 
{
    private NotesFactory(){}

    public static double assignFrequency(NotesStorage note)
    {
        switch(note)
        {   
            case C_2:
                return 65.41;
            case C_SHARP_2:
                return 69.30;
            case D_2:
                return 73.42;
            case D_SHARP_2:
                return 77.78;
            case E_2:
                return 82.41;
            case F_2:
                return 87.31;
            case F_SHARP_2:
                return 92.50;
            case G_2:
                return 98.00;
            case G_SHARP_2:
                return 103.83;
            case A_2:
                return 110.00;
            case A_SHARP_2:
                return 116.54;
            case B_2:
                return 123.47;
            case C_3:
                return 130.81;
            case C_SHARP_3:
                return 138.59;
            case D_3:
                return 146.83;
            case D_SHARP_3:
                return 155.56;
            case E_3:
                return 164.81;
            case F_3:
                return 174.61;
            case F_SHARP_3:
                return 185.00;
            case G_3:
                return 196.00;
            case G_SHARP_3:
                return 207.65;
            case A_3:
                return 220.00;
            case A_SHARP_3:
                return 233.08;
            case B_3:
                return 246.94;
            case C_4:
                return 261.63;
            case C_SHARP_4:
                return 277.18;
            case D_4:
                return 293.66;
            case D_SHARP_4:
                return 311.13;
            case E_4:
                return 329.63;
            case F_4:
                return 349.23;
            case F_SHARP_4:
                return 369.99;
            case G_4:
                return 392.00;
            case G_SHARP_4:
                return 415.30;
            case A_4:
                return 440.00;
            case A_SHARP_4:
                return 466.16;
            case B_4:
                return 493.88;
            case C_5:
                return 523.25;
            case C_SHARP_5:
                return 554.37;
            case D_5:
                return 587.33;
            case D_SHARP_5:
                return 622.25;
            case E_5:
                return 659.26;
            case F_5:
                return 698.46;
            case F_SHARP_5:
                return 739.99;
            case G_5:
                return 783.99;
            case G_SHARP_5:
                return 830.61;
            case A_5:
                return 880.00;
            case A_SHARP_5:
                return 932.33;
            case B_5:
                return 987.77;
            case C_6:
                return 1046.50;
            case C_SHARP_6:
                return 1108.73;
            case D_6:
                return 1174.66;
            case D_SHARP_6:
                return 1244.51;
            case E_6:
                return 1318.51;
            case F_6:
                return 1396.91;
            case F_SHARP_6:
                return 1479.98;
            case G_6:
                return 1567.98;
            case G_SHARP_6:
                return 1661.22;
            case A_6:
                return 1760.00;
            case A_SHARP_6:
                return 1864.66;
            case B_6:
                return 1975.63;
            default:
                throw new IllegalArgumentException(
                    "Unknown note " + note
                );
        }
    }
}