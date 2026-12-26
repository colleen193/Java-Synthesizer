public final class ArpeggioFactory {
    private ArpeggioFactory(){};

    private static int[] arpFrame;

    public static int[] create(ArpeggioStorage arp, int amount)
    {
        int[] frame;
        arpFrame = new int[amount];
        switch(arp)
        {
            case HALF_STEP:
                frame = new int[]{1};
                break;
            case WHOLE_STEP:
                frame = new int[]{2};
                break;
            case MINOR_TRIAD:
            //Based on intervals between notes in respective scale/arpeggio
                frame = new int[]{3, 4, 3, 4, 3, 3, 4};
                break;
            case MAJOR_TRIAD:
                frame = new int[]{4, 3, 4, 3, 4, 4, 3};
                break;
            case AEOLIAN_SCALE:
                frame = new int[]{2, 2, 1, 2, 2, 2, 1};
                break;
            case DORIAN_SCALE:
                frame = new int[]{2, 1, 2, 2, 2, 1, 2};
                break;
            case PHRYGIAN_SCALE:
                frame = new int[]{1, 2, 2, 2, 1, 2, 2};
                break;
            case LYDIAN_SCALE:
                frame = new int[]{2, 2, 2, 1, 2, 2, 1};
                break;
            case MIXOLYDIAN_SCALE:
                frame = new int[]{2, 2, 1, 2, 2, 1, 2};
                break;
            case IONIAN_SCALE:
                frame = new int[]{2, 1, 2, 2, 1, 2, 2};
                break;
            case LOCRIAN_SCALE:
                frame = new int[]{1, 2, 2, 1, 2, 2, 2};
                break;
            case FOURTHS:
                frame = new int[]{5};
                break;
            case TRITONE:
                frame = new int[]{6};
                break;
            case FIFTHS:
                frame = new int[]{7};
                break;
            case MINOR_SIXTHS:
                frame = new int[]{8};
                break;
            case SIXTHS:
                frame = new int[]{9};
                break;
            case DOMINANT_SEVENTHS:
                frame = new int[]{10};
                break;
            case MAJOR_SEVENTHS:
                frame = new int[]{11};
                break;
            case OCTAVE:
                frame = new int[]{12};
                break;
            default:
                throw new IllegalArgumentException(
                    "Invalid Arpeggio Type: " + arp
                );
        }
        fill(arpFrame, frame);
        return arpFrame;
    }
        
    private static void fill(int[] base, int[] values)
    {
        int j;
        for(int i = 0; i < base.length; i++)
        {
            if(i >= values.length && i < base.length)
            {
                j = 0;
            } else {
                j = i;
            }
            base[i] = values[j];
        }
    }
}
