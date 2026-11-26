import utils.Vector;

// Baseada na ConversaComTrabalhador do exemplo do Coordenador:
// uma thread por servidor, para que todos trabalhem ao mesmo tempo.
// Diferença: a conexão (Parceiro) já vem aberta, pois o mesmo servidor
// é usado várias vezes (ordenação e depois mergeamentos) antes do
// PedidoParaSair.
public class ConversaComServidor extends Thread
{
    private Parceiro     servidor;
    private String       nome;
    private Comunicado   pedido;

    private Vector<Byte> resultado = null;
    private boolean      deuCerto  = false;

    public ConversaComServidor
    (Parceiro servidor, String nome, Comunicado pedido)
    throws Exception
    {
        if (servidor==null)
            throw new Exception ("Servidor ausente");

        if (pedido==null)
            throw new Exception ("Pedido ausente");

        this.servidor = servidor;
        this.nome     = nome;
        this.pedido   = pedido;
    }

    public void run ()
    {
        try
        {
            System.out.println ("[LOG] Enviando para "+this.nome+" -> "+this.pedido);

            this.servidor.receba (this.pedido);

            Comunicado comunicado = this.servidor.envie ();

            if (comunicado instanceof Resultado) // OrdenacaoPronta ou MergeamentoPronto
            {
                this.resultado = ((Resultado)comunicado).getVetorResultante();
                this.deuCerto  = true;

                System.out.println ("[LOG] "+this.nome+" respondeu: "+comunicado);
            }
            else if (comunicado instanceof ComunicadoDeDesligamento)
                System.err.println ("O servidor "+this.nome+" foi desligado!");
        }
        catch (Exception erro)
        {
            System.err.println ("Falha com o servidor "+this.nome);
        }
        catch (OutOfMemoryError erro)
        {
            System.err.println ("Memoria insuficiente no cliente!");
        }
    }

    public boolean deuCerto ()
    {
        return this.deuCerto;
    }

    public Vector<Byte> getResultado ()
    {
        return this.resultado;
    }
}
