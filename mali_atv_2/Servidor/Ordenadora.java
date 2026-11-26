import utils.Vector;

public class Ordenadora implements Runnable
{
    private Thread tarefa = new Thread (this);

    private Vector<Byte> pedaco;
    private Vector<Byte> resultado;
    private boolean      faltouMemoria = false;

    public Ordenadora (Vector<Byte> pedaco) throws Exception
    {
        if (pedaco==null) throw new Exception ("Pedaco ausente");

        this.pedaco    = pedaco;
        this.resultado = null;
    }

    // método recursivo de ordenação
    private Vector<Byte> mergeSort (Vector<Byte> vet)
    {
        // caso base: 0 ou 1 elemento já está ordenado
        if (vet.size()<=1)
            return vet;

        int meio = vet.size()/2;

        Vector<Byte> esquerda = new Vector<Byte> ();
        Vector<Byte> direita  = new Vector<Byte> ();

        for (int i=0; i<meio; i++)
            esquerda.add (vet.get(i));

        for (int i=meio; i<vet.size(); i++)
            direita.add (vet.get(i));

        // chamadas recursivas
        esquerda = this.mergeSort (esquerda);
        direita  = this.mergeSort (direita);

        return Mergeadora.intercale (esquerda, direita);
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
            this.resultado = this.mergeSort (this.pedaco);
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
            throw new Exception ("A ordenadora ainda nao terminou; use join antes");

        if (this.faltouMemoria)
            throw new Exception ("Memoria insuficiente na ordenadora! Use um vetor menor ou rode com java -Xmx8G");

        return this.resultado;
    }
}