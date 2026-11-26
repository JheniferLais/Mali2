import utils.Vector;

public class Mergeadora implements Runnable
{
    private Thread tarefa = new Thread (this);

    private Vector<Byte> vetA;
    private Vector<Byte> vetB;
    private Vector<Byte> resultado;
    private boolean      faltouMemoria = false;

    public Mergeadora (Vector<Byte> vetA, Vector<Byte> vetB) throws Exception
    {
        if (vetA==null || vetB==null) throw new Exception ("Vetor ausente");

        this.vetA      = vetA;
        this.vetB      = vetB;
        this.resultado = null;
    }

    // intercala dois vetores ordenados (usado também pela Ordenadora)
    public static Vector<Byte> intercale (Vector<Byte> a, Vector<Byte> b)
    {
        Vector<Byte> ret = new Vector<Byte> ();

        int i=0, j=0;

        while (i<a.size() && j<b.size())
        {
            if (a.get(i).compareTo(b.get(j))<=0)
            {
                ret.add (a.get(i));
                i++;
            }
            else
            {
                ret.add (b.get(j));
                j++;
            }
        }

        while (i<a.size())
        {
            ret.add (a.get(i));
            i++;
        }

        while (j<b.size())
        {
            ret.add (b.get(j));
            j++;
        }

        return ret;
    }

    public void start ()
    {
        this.tarefa.start();
    }

    public void join () throws InterruptedException
    {
        this.tarefa.join();
    }

    public void run ()
    {
        try
        {
            this.resultado = Mergeadora.intercale (this.vetA, this.vetB);
        }
        catch (OutOfMemoryError erro)
        {
            this.resultado     = null; // libera o que der
            this.faltouMemoria = true;
        }
    }

    public Vector<Byte> getResultado () throws Exception
    {
        if (this.tarefa.isAlive())
            throw new Exception ("A mergeadora ainda nao terminou; use join antes");

        if (this.faltouMemoria)
            throw new Exception ("Memoria insuficiente na mergeadora! Use um vetor menor ou rode com java -Xmx8G");

        return this.resultado;
    }
}