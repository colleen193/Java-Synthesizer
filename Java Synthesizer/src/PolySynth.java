import com.jsyn.Synthesizer;
import com.jsyn.unitgen.LineOut;
//import com.jsyn.unitgen.UnitGenerator;
import com.softsynth.shared.time.TimeStamp;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PolySynth 
{
    private final Map<Integer, Voice> voiceMap = new HashMap<>();

    private final Synthesizer synth;

    public PolySynth(Synthesizer synth, LineOut lineOut)
    {
        this.synth = synth;
        // Create one independent voice for each mapped key.
        for (int keyCode : Chromatics.getMappedKeyCodes()) {
            Voice voice = new Voice(synth, lineOut);
            voiceMap.put(keyCode, voice);
        }
    }

    public TimeStamp createTimeStamp()
    {
        return synth.createTimeStamp();
    }

    public double getCurrentTime() 
    {
        return synth.getCurrentTime();
    }

    public void sleepUntil(double time) throws InterruptedException 
    {
        synth.sleepUntil(time);
    }

    public void noteOn(int keyCode)
    {
        Voice voice = voiceMap.get(keyCode);
        double frequency = Chromatics.getFrequency(keyCode);
        if (voice != null && frequency > 0.0) 
            {
            voice.noteOn(frequency);
        }
    }

    public void noteOff(int keyCode)
    {
        Voice voice = voiceMap.get(keyCode);
        if (voice != null) 
        {
            voice.noteOff();
        }
    }

    public void noteOn(int keyCode, double frequency, TimeStamp time)
    {
        Voice voice = voiceMap.get(keyCode);
        //double frequency = Chromatics.getFrequency(keyCode);
        if(voice != null)
            {
                voice.noteOn(frequency, time);
            }
    }

    public void noteOff(int keyCode, TimeStamp time)
    {
        if(keyCode != 0 && time != null)
            {
                Voice voice = voiceMap.get(keyCode);
                if(voice != null)
                {
                    voice.noteOff(time);
                }
        }
    }

    // Update the pitch of a note without retriggering its envelope.
    public void updateHeldNotes(Set<Integer> heldKeys) 
    {
        for (int keyCode : heldKeys) 
        {
            Voice voice = voiceMap.get(keyCode);
            double frequency = Chromatics.getFrequency(keyCode);

            if (voice != null && frequency > 0.0) 
            {
                voice.setFrequency(frequency);
            }
        }
    }

    public void allNotesOff() 
    {
        for (Voice voice : voiceMap.values()) 
        {
            voice.noteOff();
        }
    }

    public Voice getVoice(int keyCode) 
    {
        System.out.println("Debug" + Chromatics.getFrequency(keyCode));
        return voiceMap.get(keyCode);
    }

    public int getVoiceCount() 
    {
        return voiceMap.size();
    }

    public OscillatorStorage getCarrierType(int keyCode)
    {
        return voiceMap.get(keyCode).getCarrierType();
    }

    public void setCarrierTypes(OscillatorStorage type)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setCarrierType(type);
        }
    }

    //Vibrato Controls
    public void setVibratoTypes(OscillatorStorage type)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setVibratoType(type);
        }
    }

    public void setVibratoDepths(double newDepth)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setVibratoDepth(newDepth);
        }
    }

    public void setVibratoRates(double newRate)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setVibratoRate(newRate);
        }
    }

    //Tremolo Controls
    public void setTremoloTypes(OscillatorStorage type)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setTremoloType(type);
        }
    }

    public void setTremoloRates(double newRate)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setTremoloRate(newRate);
        }
    }

    public void setTremoloDepths(double newDepth)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setTremoloRate(newDepth);
        }
    }

    //Envelope Controls
    public void setEnvelopeDelay(double newDelay)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeDelay(newDelay);
        }
    }

    public void setEnvelopeAttack(double newAttack)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeAttack(newAttack);
        }
    }

    public void setEnvelopeHold(double newHold)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeHold(newHold);
        }
    }

    public void setEnvelopeDecay(double newDecay)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeDecay(newDecay);
        }
    }

    public void setEnvelopeSustain(double newSustain)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeSustain(newSustain);
        }
    }

    public void setEnvelopeRelease(double newRelease)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeRelease(newRelease);
        }
    }

    public void setEnvelopeAmplitude(double newAmp)
    {
        for(Voice voice : voiceMap.values())
        {
            voice.setEnvelopeAmplitude(newAmp);
        }
    }
}