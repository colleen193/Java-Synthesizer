import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Chromatics {

    private static final Map<Integer, Double> CHROMATICS = new HashMap<>();

    //private static final double DELTA =
          //  Math.pow(2.0, 1.0 / 12.0);
    private static int octaveShift = 0;
    private static final int MAX_OCTAVE_SHIFT = 5;
    private static final int MIN_OCTAVE_SHIFT = -5;

    static 
    {
        //2
        CHROMATICS.put(KeyEvent.VK_Z, 65.41); //C
        CHROMATICS.put(KeyEvent.VK_X, 69.30); //C#
        CHROMATICS.put(KeyEvent.VK_C, 73.42); //D
        CHROMATICS.put(KeyEvent.VK_V, 77.78); //D#
        CHROMATICS.put(KeyEvent.VK_B, 82.41); //E
        CHROMATICS.put(KeyEvent.VK_N, 87.31); //F
        CHROMATICS.put(KeyEvent.VK_M, 92.50); //F#
        CHROMATICS.put(KeyEvent.VK_COMMA, 98.00); //G
        CHROMATICS.put(KeyEvent.VK_PERIOD, 103.83); //G#
        CHROMATICS.put(KeyEvent.VK_SLASH, 110.00); //A
        CHROMATICS.put(KeyEvent.VK_SHIFT, 116.54); //A#
        CHROMATICS.put(KeyEvent.VK_CONTROL, 123.47); //B
        //3
        CHROMATICS.put(KeyEvent.VK_A, 130.81); //C
        CHROMATICS.put(KeyEvent.VK_S, 138.59); //C#
        CHROMATICS.put(KeyEvent.VK_D, 146.83); //D
        CHROMATICS.put(KeyEvent.VK_F, 155.56); //D#
        CHROMATICS.put(KeyEvent.VK_G, 164.81); //E
        CHROMATICS.put(KeyEvent.VK_H, 174.61); //F
        CHROMATICS.put(KeyEvent.VK_J, 185.00); //F#
        CHROMATICS.put(KeyEvent.VK_K, 196.00); //G
        CHROMATICS.put(KeyEvent.VK_L, 207.65); //G#
        CHROMATICS.put(KeyEvent.VK_SEMICOLON, 220.00); //A
        CHROMATICS.put(KeyEvent.VK_QUOTE, 233.08); //A#
        CHROMATICS.put(KeyEvent.VK_ENTER, 246.94); //B
        //4
        CHROMATICS.put(KeyEvent.VK_Q, 261.63); //C
        CHROMATICS.put(KeyEvent.VK_W, 277.18); //C#
        CHROMATICS.put(KeyEvent.VK_E, 293.66); //D
        CHROMATICS.put(KeyEvent.VK_R, 311.13); //D#
        CHROMATICS.put(KeyEvent.VK_T, 329.63); //E
        CHROMATICS.put(KeyEvent.VK_Y, 349.23); //F
        CHROMATICS.put(KeyEvent.VK_U, 369.99); //F#
        CHROMATICS.put(KeyEvent.VK_I, 392.00); //G
        CHROMATICS.put(KeyEvent.VK_O, 415.30); //G#
        CHROMATICS.put(KeyEvent.VK_P, 440.00); //A
        CHROMATICS.put(KeyEvent.VK_OPEN_BRACKET, 466.16); //A#
        CHROMATICS.put(KeyEvent.VK_CLOSE_BRACKET, 493.88); //B
        //5
        CHROMATICS.put(KeyEvent.VK_1, 523.25); //C
        CHROMATICS.put(KeyEvent.VK_2, 554.37); //C#
        CHROMATICS.put(KeyEvent.VK_3, 587.33); //D
        CHROMATICS.put(KeyEvent.VK_4, 622.25); //D#
        CHROMATICS.put(KeyEvent.VK_5, 659.26); //E
        CHROMATICS.put(KeyEvent.VK_6, 698.46); //F
        CHROMATICS.put(KeyEvent.VK_7, 739.99); //F#
        CHROMATICS.put(KeyEvent.VK_8, 783.99); //G
        CHROMATICS.put(KeyEvent.VK_9, 830.61); //G#
        CHROMATICS.put(KeyEvent.VK_0, 880.00); //A
        CHROMATICS.put(KeyEvent.VK_MINUS, 932.33); //A#
        CHROMATICS.put(KeyEvent.VK_EQUALS, 987.77); //B
        //6
        CHROMATICS.put(KeyEvent.VK_F1, 1046.50); //C
        CHROMATICS.put(KeyEvent.VK_F2, 1108.73); //C#
        CHROMATICS.put(KeyEvent.VK_F3, 1174.66); //D
        CHROMATICS.put(KeyEvent.VK_F4, 1244.51); //D#
        CHROMATICS.put(KeyEvent.VK_F5, 1318.51); //E
        CHROMATICS.put(KeyEvent.VK_F6, 1396.91); //F
        CHROMATICS.put(KeyEvent.VK_F7, 1479.98); //F#
        CHROMATICS.put(KeyEvent.VK_F8, 1567.98); //G
        CHROMATICS.put(KeyEvent.VK_F9, 1661.22); //G#
        CHROMATICS.put(KeyEvent.VK_F10, 1760.00); //A
        CHROMATICS.put(KeyEvent.VK_F11, 1864.66); //A#
        CHROMATICS.put(KeyEvent.VK_F12, 1975.53); //B
    }

    public static double getFrequency(int keyCode)
    {       
        Double baseFrequency = CHROMATICS.get(keyCode);

        if (baseFrequency == null) 
        {
            return 0.0;
        }

        return Math.scalb(baseFrequency, octaveShift);
    }

    public static void downOctave()
    {
        if (octaveShift > MIN_OCTAVE_SHIFT) {
            octaveShift--;
        }
    }

    public static void upOctave()
    {
        if (octaveShift < MAX_OCTAVE_SHIFT) {
            octaveShift++;
        }
    }

    public static int getOctaveShift()
    {
        return octaveShift;
    }

    public static Set<Integer> getMappedKeyCodes()
    {
        return Collections.unmodifiableSet(
            new HashSet<>(CHROMATICS.keySet())
        );
    }

    public static boolean isMappedKey(int keyCode)
    {
        return CHROMATICS.containsKey(keyCode);
    }

    public static int getKeyCode(double frequency)
    {
        for(Integer keyCode : CHROMATICS.keySet())
            {
                double localFreq = getFrequency(keyCode);
                if(withinRange(localFreq, frequency))
                    {
                        return keyCode;
                    }
            }
        throw new IllegalArgumentException(
            "Error: Invalid Frequency"
        );
    }

    public static boolean withinRange(double first, double second)
    {
        double lower = second - 2;
        double higher = second + 2;
        if(first >= lower && first <= higher)
            {
                return true;
            }
            return false;
    }
}