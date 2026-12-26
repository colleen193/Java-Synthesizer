import java.util.List;
import java.util.ArrayList;
public class ArpeggioList {
    private List<Arpeggio> arpeggioList = new ArrayList<>();;
    public ArpeggioList(){}

    public void add(Arpeggio arp)
    {
        arpeggioList.add(arp);
    }

    public void remove(Arpeggio arp)
    {
        arpeggioList.remove(arp);
    }

    public void print()
    {
        for(int i = 0; i < arpeggioList.size(); i++)
        {
            System.out.println(i + 1 + ". " + arpeggioList.get(i).print());
        }
    }

    public Arpeggio get(int i)
    {
        return arpeggioList.get(i);
    }

    public int getLength()
    {
        return arpeggioList.size();
    }

    public void start(int i)
    {
        arpeggioList.get(i).start();
    }

    public void stop(int i)
    {
        arpeggioList.get(i).stop();
    }

    public void startAll()
    {
        for(Arpeggio i : arpeggioList)
        {
            i.start();
        }
    }

    public void stopAll()
    {
        for(Arpeggio i : arpeggioList)
        {
            i.stop();
        }
    }

    public void clear()
    {
        for(Arpeggio i : arpeggioList)
        {
            i.delete();
        }
    }

    public void reverse(int i)
    {
        arpeggioList.get(i).reverse();
    }
}
