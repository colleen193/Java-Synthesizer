import com.jsyn.Synthesizer;
import com.jsyn.unitgen.LineOut;
import com.jsyn.unitgen.UnitOscillator;
import com.softsynth.shared.time.TimeStamp;
import com.jsyn.unitgen.Add;
import com.jsyn.unitgen.Multiply;
import com.jsyn.unitgen.MultiplyAdd;

public class Voice {
    // All oscillator are the super class "UnitOscillator" so that their oscillator can be adjusted by the user
    // Original oscillator subject to modulation
    private UnitOscillator carrier;
    // Low-Frequency modulators
    private UnitOscillator vibratoModulator;
    private UnitOscillator tremoloModulator;

    private AmplitudeEnvelope envelope;

    private final Add vibratoOutput;
    private double vibratoDepth;
    private double vibratoRate;
    // Record of the frequency of the key the user originally pressed before multipliers and modulation
    private double baseFrequency = 0;

    private final MultiplyAdd tremoloOutput;
    private final Multiply amplitudeMultiplier;
    private double tremoloDepth;
    private double tremoloRate;
    // Terminus of all sounds, the user's headphones/speakers/audio device
    private final LineOut lineOut;
    // Interface that holds all sound componenets
    private final Synthesizer synth;

    private OscillatorStorage carrierType = OscillatorStorage.SAWTOOTH;
    private OscillatorStorage vibratoType = OscillatorStorage.SINE;
    private OscillatorStorage tremoloType = OscillatorStorage.SINE;

    public Voice(Synthesizer synth, LineOut lineOut) 
    {
        this.lineOut = lineOut;
        this.synth = synth;

        carrier = OscillatorFactory.create(carrierType);
       
        vibratoModulator = OscillatorFactory.create(vibratoType);
        vibratoOutput = new Add();
       
        tremoloModulator = OscillatorFactory.create(tremoloType);
        tremoloOutput = new MultiplyAdd();
        amplitudeMultiplier = new Multiply();

        synth.add(carrier);
        synth.add(vibratoModulator);
        synth.add(vibratoOutput);
        synth.add(tremoloModulator);
        synth.add(tremoloOutput);
        synth.add(amplitudeMultiplier);
        // 0-1 HZ suggested
        vibratoDepth = 0.0; //HZ
        // 1-10 HZ suggested
        vibratoRate = 0.2; //HZ
        vibratoModulator.amplitude.set(vibratoRate);
        vibratoModulator.frequency.set(vibratoDepth);
        // Adds the two outputs togather. finalOutput = output of carrier.frequency + output of vibratoModulator
        // Output of lf vibrato modulator is the first input of vibratoOutput
        vibratoModulator.output.connect(vibratoOutput.inputA);
        // Filler value before keyboard inputs are given
        vibratoOutput.inputB.set(100);
        vibratoOutput.output.connect(carrier.frequency);
        // Should be between 0 and 1
        tremoloDepth = 0.2;
        // 1-10 HZ
        tremoloRate = 1.0;
        tremoloModulator.amplitude.set(1.0);
        tremoloModulator.frequency.set(tremoloRate);
        // (InputA * InputB) + InputC
        tremoloModulator.output.connect(tremoloOutput.inputA);
        // Scale the Low-Frequency Modulator and add an offset/multiplier (depth)
        // Output gain ranges between 0.5 and 1.0
        tremoloOutput.inputB.set(tremoloDepth / 2.0);
        tremoloOutput.inputC.set(1.0 - tremoloDepth / 2.0);
        // Set up this voice's individual envelope.
        envelope = new AmplitudeEnvelope(
            synth,
            0.0,   // Delay
            0.1, // Attack
            0.0,   // Hold
            0.3,  // Decay
            0.45,  // Sustain
            1.2,  // Release
            0.52   // Maximum amplitude
        );

        // Envelope controls the oscillator's amplitude.
        envelope.getEnvelopeDAHDSR().output.connect(amplitudeMultiplier.inputA);
        // Tremolo output is multiplied by envelope's output
        tremoloOutput.output.connect(amplitudeMultiplier.inputB);
        // Connect the final tremolo frequency to the amplitude of the carrier
        amplitudeMultiplier.output.connect(carrier.amplitude);

        // Connect oscillator to shared stereo output.
        carrier.output.connect(0, lineOut.input, 0);
        carrier.output.connect(0, lineOut.input, 1);

        installCarrier(carrierType);
    }
    // Disconnects carrier inputs and outputs. and reconnects them when new carrier type replaced the old one
    private void installCarrier(OscillatorStorage type)
    {
        UnitOscillator temp = OscillatorFactory.create(type);
        if(carrier != null)
        {
            vibratoOutput.output.disconnect(carrier.frequency);
            envelope.getOutput().disconnect(carrier.amplitude);
            amplitudeMultiplier.output.disconnect(carrier.amplitude);
            carrier.output.disconnect(0, lineOut.input, 0);
            carrier.output.disconnect(0, lineOut.input, 1);

            synth.remove(carrier);
        }

        carrier = temp;
        carrierType = type;
        amplitudeMultiplier.output.connect(carrier.amplitude);
        vibratoOutput.output.connect(carrier.frequency);
        envelope.getOutput().connect(carrier.amplitude);
        carrier.output.connect(0, lineOut.input, 0);
        carrier.output.connect(0, lineOut.input, 1);
        synth.add(carrier);
    }

    public void noteOn(double frequency)
    {
        // Carrier output is channeled through vibrato and envelope, it does not need to be set
        if (frequency > 0.0) 
        {
            baseFrequency = frequency;
            vibratoOutput.inputB.set(baseFrequency);
            envelope.noteOn();
        }
    }

    public void noteOff()
    {
        envelope.noteOff();
    }
    // TimeStamped note for arpeggios
    public void noteOn(double frequency, TimeStamp time) 
    {
        if (frequency > 0.0) 
            {

            baseFrequency = frequency;

            vibratoOutput.inputB.set(frequency, time);

            envelope.noteOn(time);
        }
    }   

    public void noteOff(TimeStamp time)
    {
        envelope.noteOff(time);
    }

    public void setFrequency(double frequency) 
    {
        if (frequency > 0.0) 
        {
            baseFrequency = frequency;
            vibratoOutput.inputB.set(baseFrequency);
        }
    }

    public double getFrequency() 
    {
        return baseFrequency;
    }

    public OscillatorStorage getCarrierType()
    {
        return carrierType;
    }

    public OscillatorStorage getVibratoType()
    {
        return vibratoType;
    }

    public OscillatorStorage getTremoloType()
    {
        return tremoloType;
    }

    public double getVibratoDepth()
    {
        return vibratoDepth;
    }

    public double getVibratoRate()
    {
        return vibratoRate;
    }

    public void setVibratoDepth(double newDepth)
    {
        vibratoDepth = newDepth;
        vibratoModulator.amplitude.set(vibratoRate);
    }

    public void setVibratoRate(double newRate)
    {
        vibratoRate = newRate;
        vibratoModulator.frequency.set(vibratoRate);
    }

    private void installVibratoModulator(OscillatorStorage type)
    {
        UnitOscillator temp = OscillatorFactory.create(type);
        if(vibratoModulator != null)
        {
            vibratoModulator.output.disconnect(vibratoOutput.inputA);
            synth.remove(vibratoModulator);
        }

        vibratoModulator = temp;
        vibratoType = type;

        vibratoModulator.output.connect(vibratoOutput.inputA);
        synth.add(vibratoModulator);
    }

    private void installTremoloModulator(OscillatorStorage type)
    {
        UnitOscillator temp = OscillatorFactory.create(type);
        if(tremoloModulator != null)
        {
            tremoloModulator.output.disconnect(tremoloOutput.inputA);
            tremoloOutput.output.disconnect(amplitudeMultiplier.inputB);
            synth.remove(tremoloModulator);
        }
       
        tremoloModulator = temp;
        tremoloType = type;

        tremoloModulator.output.connect(tremoloOutput.inputA);
        // Restore current tremolo settings
        tremoloModulator.amplitude.set(1.0);
        tremoloModulator.frequency.set(tremoloRate);

        synth.add(tremoloModulator);
    }

    public void setCarrierType(OscillatorStorage type)
    {
        if(type != null && type != carrierType)
        {
            installCarrier(type);
        }
    }

    public void setVibratoType(OscillatorStorage type)
    {
        if(type != null && type != vibratoType)
        {
            installVibratoModulator(type);
        }
    }

    public void setTremoloType(OscillatorStorage type)
    {
        if(type != null && type != tremoloType)
        {
            installTremoloModulator(type);
        }
    }

    public void setTremoloRate(double newRate)
    {
        tremoloRate = newRate;
        tremoloModulator.frequency.set(tremoloRate);
    }

    public void setTremoloDepth(double newDepth)
    {
        tremoloDepth = newDepth;
        tremoloOutput.inputB.set(tremoloDepth);
    }

    //Envelope Controls
    public void setEnvelopeDelay(double value) 
    {
        envelope.setDelay(value);
    }

    public void setEnvelopeAttack(double value) 
    {
        envelope.setAttack(value);
    }

    public void setEnvelopeHold(double value) 
    {
        envelope.setHold(value);
    }

    public void setEnvelopeDecay(double value) 
    {
        envelope.setDecay(value);
    }

    public void setEnvelopeSustain(double value) 
    {
        envelope.setSustain(value);
    }

    public void setEnvelopeRelease(double value) 
    {
        envelope.setRelease(value);
    }

    public void setEnvelopeAmplitude(double value) 
    {
        envelope.setAmplitude(value);
    }
}
