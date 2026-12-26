import com.jsyn.Synthesizer;
import com.jsyn.ports.UnitOutputPort;
import com.jsyn.unitgen.EnvelopeDAHDSR;
import com.softsynth.shared.time.TimeStamp;

public class AmplitudeEnvelope 
{
    private final EnvelopeDAHDSR envelope;

    public AmplitudeEnvelope(
            Synthesizer synth,
            double delay,
            double attack,
            double hold,
            double decay,
            double sustain,
            double release,
            double amplitude) {

        checkTime(delay);
        checkTime(attack);
        checkTime(hold);
        checkTime(decay);
        checkTime(release);
        checkLevel(sustain);
        checkLevel(amplitude);

        envelope = new EnvelopeDAHDSR();
        synth.add(envelope);

        envelope.delay.set(delay);
        envelope.attack.set(attack);
        envelope.hold.set(hold);
        envelope.decay.set(decay);
        envelope.sustain.set(sustain);
        envelope.release.set(release);

        // Maximum output amplitude of this envelope.
        envelope.amplitude.set(amplitude);

        // Start in the released state.
        envelope.input.set(0.0);
    }
    public EnvelopeDAHDSR getEnvelopeDAHDSR()
    {
        return envelope;
    }
    // Trigger the envelope.
    public void noteOn() 
    {
        envelope.input.set(1.0);
    }

    // Release the envelope.
    public void noteOff() 
    {
        envelope.input.set(0.0);
    }

    public void noteOn(TimeStamp time)
    {
        envelope.input.set(1.0, time);
    }

    public void noteOff(TimeStamp time)
    {
        envelope.input.set(0.0, time);
    }

    // Access the output for connection to another unit.
    public UnitOutputPort getOutput() 
    {
        return envelope.getOutput();
    }

    public double getCurrentVolume()
    {
        return envelope.output.getValue();
    }

    public double getDelay() 
    {
        return envelope.delay.get();
    }

    public double getAttack() 
    {
        return envelope.attack.get();
    }

    public double getHold() 
    {
        return envelope.hold.get();
    }

    public double getDecay() 
    {
        return envelope.decay.get();
    }

    public double getSustain() 
    {
        return envelope.sustain.get();
    }

    public double getRelease() 
    {
        return envelope.release.get();
    }

    public void setDelay(double value) 
    {
        checkTime(value);
        envelope.delay.set(value);
    }

    public void setAttack(double value) 
    {
        checkTime(value);
        envelope.attack.set(value);
    }

    public void setHold(double value) 
    {
        checkTime(value);
        envelope.hold.set(value);
    }

    public void setDecay(double value) 
    {
        checkTime(value);
        envelope.decay.set(value);
    }

    public void setSustain(double value) 
    {
        checkLevel(value);
        envelope.sustain.set(value);
    }

    public void setRelease(double value) 
    {
        checkTime(value);
        envelope.release.set(value);
    }

    public void setAmplitude(double value) 
    {
        checkLevel(value);
        envelope.amplitude.set(value);
    }

    private static void checkTime(double value) 
    {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(
                "Envelope times must be finite and non-negative."
            );
        }
    }

    private static void checkLevel(double value) 
    {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(
                "Envelope levels must be between 0.0 and 1.0."
            );
        }
    }
}