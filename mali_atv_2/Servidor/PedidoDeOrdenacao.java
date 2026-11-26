import utils.Vector;

// o CLIENTE manda um pedaço do vetor para o SERVIDOR ordenar
public class PedidoDeOrdenacao extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private Vector<Byte> vetor;

    public PedidoDeOrdenacao (Vector<Byte> vetor) throws Exception
    {
        if (vetor==null)
            throw new Exception ("Vetor ausente");

        this.vetor = vetor;
    }

    public Vector<Byte> getVetor ()
    {
        return this.vetor;
    }

    public String toString ()
    {
        return ("ordenacao de "+this.vetor.size()+" elemento(s)");
    }
}
