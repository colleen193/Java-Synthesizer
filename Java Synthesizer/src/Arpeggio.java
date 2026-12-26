import java.util.ArrayList;
import java.util.List;

import com.jsyn.Synthesizer;
import com.jsyn.unitgen.LineOut;
import com.softsynth.shared.time.TimeStamp;

import java.awt.event.KeyEvent;

public final class Arpeggio 
{
    private static final double DELTA = Math.pow(2.0, 1.0 / 12.0);
    private volatile Thread arpThread;

    private static final double LOOK_AHEAD = 0.05;


    private static class ArpeggioNote
    {
        final int keyCode;
        final double frequency;

        ArpeggioNote(int keyCode, double frequency)
        {
            this.keyCode = keyCode;
            this.frequency = frequency;
        }   
    }

    // <Keycode, Frequency>
    private final List<ArpeggioNote> arpeggio = new ArrayList<>();

    private PolySynth polySynth;
    private final String name;
    private final double startingFreq;
    private final int amount;
    private final double stepDuration;
    private final double noteDuration;
    private final ArpeggioStorage type;
    boolean running = false;

    public Arpeggio(Synthesizer synth, LineOut lineOut, String name, double stepDuration, double noteDuration, int amount, double startingFreq, ArpeggioStorage type)
    {
        if(amount <= 0)
        {
            throw new IllegalArgumentException(
                "Error: an arpeggio must have one or more notes"
            );
        }
        if(stepDuration <= 0 || !Double.isFinite(stepDuration))
        {
            throw new IllegalArgumentException(
                "Error: the duration of each step of an arpeggio must be positive"
            );
        }
        if(noteDuration <= 0 || !Double.isFinite(noteDuration))
        {
            throw new IllegalArgumentException(
                "Error: the note duration must be positive"
            );
        }
        if(startingFreq <= 0 || !Double.isFinite(startingFreq))
        {
            throw new IllegalArgumentException(
                "Error: starting frequency must be positive"
            );
        }
        polySynth = new PolySynth(synth, lineOut);
        this.name = name;
        this.stepDuration = stepDuration;
        this.noteDuration = noteDuration;
        this.amount = amount;
        this.startingFreq = startingFreq;
        this.type = type;
        create(type);

        arpThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted())
            {
                TimeStamp on = polySynth.createTimeStamp().makeRelative(0.05);
                for(ArpeggioNote note : arpeggio)
                {
                    TimeStamp off = on.makeRelative(noteDuration);
                    polySynth.noteOn(note.keyCode, note.frequency, on);
                    polySynth.noteOff(note.keyCode, off);

                    //System.out.println("Playing " + note.frequency + " Hz at " + on.getTime());
                    on = on.makeRelative(stepDuration);
                }
            }
        });
    }

    private List<ArpeggioNote> create(ArpeggioStorage type)
    {
        arpeggio.clear();
        double deFactoFreq = startingFreq;
        int[] intervals = ArpeggioFactory.create(type, amount);
        double realFreq = 0;
        for(int i = 0; i < amount; i++)
        {
            //roundedFreq = Math.round(localFreq * Math.pow(10, 2)) / Math.pow(10, 2);
            System.out.println(deFactoFreq);
            if(deFactoFreq > 1483)
            {
                break;
            }
            int keyCode = Chromatics.getKeyCode(deFactoFreq);

            realFreq = Chromatics.getFrequency(keyCode);
            if(keyCode == 0)
            {
                throw new IllegalArgumentException(
                    "Error: Frequency " + deFactoFreq + " Hz does not corrspond to a mapped key"
                );
            }
            arpeggio.add(new ArpeggioNote(keyCode, realFreq));
            deFactoFreq *= Math.pow(DELTA, intervals[i]);
        }
        preview();
        return arpeggio;
    }

 
    public synchronized void start() 
    {
        if (arpeggio.isEmpty()) {
            throw new IllegalStateException(
                "Create an arpeggio before playing it."
            );
        }

        // Don't start a second copy of the same arpeggio.
        if (arpThread != null && arpThread.isAlive()) 
            {
                return;
            }

        // A new Thread is required every time playback restarts.
        Thread newThread = new Thread(
            this::playLoop,
            "Arpeggio-" + name
        );

        newThread.setDaemon(true);

        arpThread = newThread;
        newThread.start();
    }

    public void stop() 
    {
        Thread worker;

        synchronized (this) {
            worker = arpThread;

            if (worker != null) {
                worker.interrupt();
            }
        }

        // Wait for the scheduler to finish cleaning up.
        if (worker != null && worker != Thread.currentThread()) 
        {
            try {
                worker.join();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isRunning()
    {
        Thread worker = arpThread;
        return worker != null && worker.isAlive();
    }


    private void playLoop() {

        // Track notes with scheduled releases.
        java.util.Map<Integer, Double> scheduledOff = new java.util.HashMap<>();

        java.util.Map<Integer, Double> scheduledOn = new java.util.HashMap<>();

        // Establish one timeline for the entire arpeggio.
        double nextOnTime = polySynth.getCurrentTime() + LOOK_AHEAD;

        try {

            while (!Thread.currentThread().isInterrupted()) 
            {
                for (ArpeggioNote note : arpeggio) 
                {

                    // Check whether playback has been interrupted.
                    if (Thread.currentThread().isInterrupted()) 
                    {
                        break;
                    }

                    // Schedule note-on and note-off.
                    TimeStamp on = new TimeStamp(nextOnTime);
                    TimeStamp off = on.makeRelative(noteDuration);

                    polySynth.noteOn(note.keyCode, note.frequency, on);

                    polySynth.noteOff(note.keyCode, off);

                    scheduledOn.put(note.keyCode, on.getTime());

                    scheduledOff.put(note.keyCode, off.getTime());

                    // Advance to the next step.
                    nextOnTime += stepDuration;

                    // Wait until the next scheduled step.
                    polySynth.sleepUntil(nextOnTime);

                    // Remove notes whose scheduled releases have passed.
                    double currentTime = polySynth.getCurrentTime();

                    java.util.Iterator<
                        java.util.Map.Entry<Integer, Double>
                        > iterator = scheduledOff.entrySet().iterator();

                    while (iterator.hasNext()) {

                        java.util.Map.Entry<Integer, Double> entry =
                                iterator.next();

                        if (entry.getValue() <= currentTime) {

                            scheduledOn.remove(entry.getKey());
                            iterator.remove();
                        }
                    }
                }
            }

        } catch (InterruptedException e) {
            // Expected when the user stops the arpeggio.
            Thread.currentThread().interrupt();

        } finally {

            // Release any notes still active or scheduled.
            double currentTime = polySynth.getCurrentTime();

            for (java.util.Map.Entry<Integer, Double> entry : scheduledOn.entrySet()) 
            {
                double noteOnTime = entry.getValue();

                // Make sure a pending note-on happens before its release.
                double releaseTime = Math.max(currentTime + 0.01, noteOnTime + 0.01);

                polySynth.noteOff(entry.getKey(), new TimeStamp(releaseTime));
            }

            synchronized (this) {

                if (arpThread == Thread.currentThread()) {
                    arpThread = null;
                }   
            }
        }
    }
    public List<ArpeggioNote> getArpeggio()
    {
        return arpeggio;
    }

    public void preview()
    {
        if(arpeggio.isEmpty())
        {
            throw new IllegalStateException(
                "Error: create an arpeggio before previewing it"
            );
        }
        TimeStamp on = polySynth.createTimeStamp().makeRelative(0.05);
        for(ArpeggioNote note : arpeggio)
        {
            TimeStamp off = on.makeRelative(noteDuration);
            polySynth.noteOn(note.keyCode, note.frequency, on);
            polySynth.noteOff(note.keyCode, off);

            System.out.println("Playing " + note.frequency + " Hz at " + on.getTime());
            on = on.makeRelative(stepDuration);
        }
    }

    public void delete()
    {
        arpeggio.clear();
    }

    public String print()
    {
        String arpString = " \"" + name + "\" | " + polySynth.getCarrierType(KeyEvent.VK_0) + " - ";

        for(ArpeggioNote note : arpeggio)
        {
            arpString += "[" + note.keyCode + ", " + note.frequency + "], ";
        }
        return arpString;
    }

    public String getName()
    {
        return name;
    }

    public PolySynth getPolySynth()
    {
        return polySynth;
    }

    public void reverse()
    {
        for(int i = 0; i < arpeggio.size() - 1; i++)
        {
            if(i == arpeggio.size() - i)
            {
                ArpeggioNote temp = arpeggio.get(arpeggio.size() - i);
                arpeggio.set(arpeggio.size() - 1, arpeggio.get(i));
                arpeggio.set(i, temp);
            }
            return;
        }
    }
}