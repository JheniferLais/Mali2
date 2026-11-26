import utils.Vector;

// o CLIENTE manda para o SERVIDOR dois resultados de ordenação
// (ambos já ordenados) para que ele os intercale em um só
public class PedidoDeMergeamento extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private Vector<Byte> vetA;
    private Vector<Byte> vetB;

    public PedidoDeMergeamento (Vector<Byte> vetA, Vector<Byte> vetB) throws Exception
    {
        if (vetA==null || vetB==null)
            throw new Exception ("Vetor ausente");

        this.vetA = vetA;
        this.vetB = vetB;
    }

    public Vector<Byte> getVetA ()
    {
        return this.vetA;
    }

    public Vector<Byte> getVetB ()
    {
        return this.vetB;
    }

    public String toString ()
    {
        return ("mergeamento de "+this.vetA.size()+" + "+this.vetB.size()+" elemento(s)");
    }
}
