import utils.Vector;

// resposta do SERVIDOR contendo o vetor resultante;
// especializada em OrdenacaoPronta e MergeamentoPronto
public class Resultado extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private Vector<Byte> vetorResultante;

    public Resultado (Vector<Byte> vetorResultante) throws Exception
    {
        if (vetorResultante==null)
            throw new Exception ("Vetor ausente");

        this.vetorResultante = vetorResultante;
    }

    public Vector<Byte> getVetorResultante ()
    {
        return this.vetorResultante;
    }

    public String toString ()
    {
        return (this.vetorResultante.size()+" elemento(s)");
    }
}
