import utils.Vector;

// resposta a um PedidoDeMergeamento: contém o vetor intercalado
public class MergeamentoPronto extends Resultado
{
    private static final long serialVersionUID = 1L;

    public MergeamentoPronto (Vector<Byte> vetorResultante) throws Exception
    {
        super (vetorResultante);
    }

    public String toString ()
    {
        return ("mergeamento pronto: "+super.toString());
    }
}
