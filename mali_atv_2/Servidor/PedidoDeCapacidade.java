// o CLIENTE pergunta ao SERVIDOR quantos processadores ele tem, para
// poder dividir o vetor proporcionalmente ao poder computacional de cada um
public class PedidoDeCapacidade extends Comunicado
{
    private static final long serialVersionUID = 1L;

    public String toString ()
    {
        return "pedido de capacidade";
    }
}
