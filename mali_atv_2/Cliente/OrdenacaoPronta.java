import utils.Vector;

// resposta a um PedidoDeOrdenacao: contém o pedaço já ordenado
public class OrdenacaoPronta extends Resultado
{
    private static final long serialVersionUID = 1L;

    public OrdenacaoPronta (Vector<Byte> vetorResultante) throws Exception
    {
        super (vetorResultante);
    }

    public String toString ()
    {
        return ("ordenacao pronta: "+super.toString());
    }
}
