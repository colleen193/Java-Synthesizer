// To Do: Repeat Arp in Background; fix tremolo; add filter (filterfourpoles); add custom arpeggio generator rather than presets
// All keys rom Z-ctrl, a - enter, q - ], 1 - =, and F1 - F12 are available notes. Left and right arrow keys control octave multiplier. Backspace goes to menu, where the terminal is used
//Click on the window for your inputs to be read (that are not controlled in the terminal)
import com.jsyn.JSyn;
import com.jsyn.Synthesizer;
import com.jsyn.unitgen.LineOut;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Commands {

    private PolySynth polySynth;

    // Musical keys currently being held.
    private final Set<Integer> heldKeys = new HashSet<>();

    // Octave-control keys currently being held.
    private final Set<Integer> heldControls = new HashSet<>();

    private Synthesizer synth;
    private LineOut lineOut;

    private JFrame frame;
    private JPanel panel;

    private Menu menu;

    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> {
            Commands app = new Commands();
            app.setUp();
        });
    }

    public void setUp() {

        // Create synthesizer and output.
        synth = JSyn.createSynthesizer();
        lineOut = new LineOut();

        synth.add(lineOut);

        // Creates all individual voices.
        polySynth = new PolySynth(synth, lineOut);

        synth.start();
        lineOut.start();

        // Create keyboard window and panel
        frame = new JFrame("Java Synthesizer");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);

        panel = new JPanel();
        panel.setFocusable(true);

        panel.addKeyListener(new KeyListener() {

            @Override
            public void keyPressed(KeyEvent e) {

                int keyCode = e.getKeyCode();

                // Octave controls.
                if (keyCode == KeyEvent.VK_LEFT ||
                    keyCode == KeyEvent.VK_RIGHT ||
                    keyCode == KeyEvent.VK_BACK_SPACE) {

                    if (heldControls.add(keyCode)) {

                        if (keyCode == KeyEvent.VK_LEFT) {
                            Chromatics.downOctave();
                            System.out.println("OCTAVE DOWN");
                        } else if (keyCode == KeyEvent.VK_RIGHT) {
                            Chromatics.upOctave();
                            System.out.println("OCTAVE UP");
                        } else {
                            menu.run();
                            System.out.println("------SYNTH------");
                        }

                        // Retune currently held notes.
                        polySynth.updateHeldNotes(heldKeys);
                    }

                    return;
                }
                // Checks if key input belongs in HashMap in Chromatics class
                double frequency = Chromatics.getFrequency(keyCode);

                if (frequency > 0.0 && heldKeys.add(keyCode)) {

                    polySynth.noteOn(keyCode);

                    System.out.println(
                        "Pressed: " + e.getKeyChar()
                        + " -> " + frequency + " Hz"
                    );
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {

                int keyCode = e.getKeyCode();

                if (heldKeys.remove(keyCode)) {

                    polySynth.noteOff(keyCode);

                    System.out.println(
                        "Released: " + e.getKeyChar()
                    );
                }

                // Remove octave controls from their held set.
                heldControls.remove(keyCode);
            }

            @Override
            public void keyTyped(KeyEvent e) {
                // Not needed.
            }
        });

        // Clicking the panel restores keyboard focus.
        panel.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
            }
        });

        // Prevent stuck notes if the window loses focus.
        frame.addWindowFocusListener(new WindowAdapter() {

            @Override
            public void windowLostFocus(WindowEvent e) {

                polySynth.allNotesOff();

                heldKeys.clear();
                heldControls.clear();
            }
        });

        frame.add(panel);
        frame.setVisible(true);

        SwingUtilities.invokeLater(() -> {
            panel.requestFocusInWindow();
        });

        System.out.println("Synthesizer ready.");
        System.out.println(
            "Voices available: " + polySynth.getVoiceCount()
        );
        //menuThread = new Thread(new Menu(polySynth), "synth-menu");
        //menuThread.setDaemon(true);

        menu = new Menu(polySynth, synth, lineOut);
        System.out.println("------SYNTH------");
    }

    public Set<Integer> getHeldKeys() {

        return Collections.unmodifiableSet(
            new HashSet<>(heldKeys)
        );
    }

}

