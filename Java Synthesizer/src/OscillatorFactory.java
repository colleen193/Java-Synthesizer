import com.jsyn.unitgen.UnitOscillator;
import com.jsyn.unitgen.SineOscillator;
import com.jsyn.unitgen.SquareOscillator;
import com.jsyn.unitgen.TriangleOscillator;
import com.jsyn.unitgen.SawtoothOscillator;
import com.jsyn.unitgen.SawtoothOscillatorBL;
import com.jsyn.unitgen.SawtoothOscillatorDPW;
import com.jsyn.unitgen.PulseOscillator;
import com.jsyn.unitgen.PulseOscillatorBL;
import com.jsyn.unitgen.RedNoise;
import com.jsyn.unitgen.ImpulseOscillator;
import com.jsyn.unitgen.ImpulseOscillatorBL;
import com.jsyn.unitgen.MorphingOscillatorBL;
import com.jsyn.unitgen.SineOscillatorPhaseModulated;
import com.jsyn.unitgen.SquareOscillatorBL;

public final class OscillatorFactory {
    private OscillatorFactory(){}

    public static UnitOscillator create(OscillatorStorage type)
    {
        switch(type)
        {
            case SINE:
                return new SineOscillator();
            case TRIANGLE:
                return new TriangleOscillator();
            case SAWTOOTH:
                return new SawtoothOscillator();
            case SAWTOOTH_BL:
                return new SawtoothOscillatorBL();
            case PULSE:
                return new PulseOscillator();
            case PULSE_BL:
                return new PulseOscillatorBL();
            case IMPULSE:
                return new ImpulseOscillator();
            case IMPULSE_BL:
                return new ImpulseOscillatorBL();
            case RED_NOISE:
                return new RedNoise();
            case SQUARE:
                return new SquareOscillator();
            case SAWTOOTH_DPW:
                return new SawtoothOscillatorDPW();
            case SQUARE_BL:
                return new SquareOscillatorBL();
            case MORPHING_BL:
                return new MorphingOscillatorBL();
            case SINE_PHASE_MODULATED:
                return new SineOscillatorPhaseModulated();
            default:
                throw new IllegalArgumentException(
                    "Unsupported Oscillator type " + type
                );
        }
    }
}