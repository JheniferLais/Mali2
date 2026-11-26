// resposta ao PedidoDeCapacidade
public class Capacidade extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int processadores;

    public Capacidade (int processadores)
    {
        this.processadores = processadores;
    }

    public int getProcessadores ()
    {
        return this.processadores;
    }

    public String toString ()
    {
        return this.processadores+" processador(es)";
    }
}
