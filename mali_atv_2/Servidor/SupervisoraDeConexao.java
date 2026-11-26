import java.io.*;
import java.net.*;
import java.util.*;
import utils.Vector;

public class SupervisoraDeConexao extends Thread
{
    private Parceiro            usuario;
    private Socket              conexao;
    private ArrayList<Parceiro> usuarios;

    public SupervisoraDeConexao
    (Socket conexao, ArrayList<Parceiro> usuarios)
    throws Exception
    {
        if (conexao==null)
            throw new Exception ("Conexao ausente");

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.conexao  = conexao;
        this.usuarios = usuarios;
    }

    public void run ()
    {
        ObjectOutputStream transmissor;
        try
        {
            // ADAPTACAO: BufferedOutputStream deixa o envio de vetores grandes
            // MUITO mais rapido; o flush manda o cabecalho logo, senao o
            // cliente fica esperando por ele
            transmissor =
            new ObjectOutputStream(
            new BufferedOutputStream(
            this.conexao.getOutputStream()));
            transmissor.flush();
        }
        catch (Exception erro)
        {
            return;
        }

        ObjectInputStream receptor=null;
        try
        {
            receptor=
            new ObjectInputStream(
            new BufferedInputStream(
            this.conexao.getInputStream()));
        }
        catch (Exception err0)
        {
            try
            {
                transmissor.close();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }

        try
        {
            this.usuario =
            new Parceiro (this.conexao,
                          receptor,
                          transmissor);
        }
        catch (Exception erro)
        {} // sei que passei os parametros corretos

        try
        {
            synchronized (this.usuarios)
            {
                this.usuarios.add (this.usuario);
            }

            for(;;)
            {
                Comunicado comunicado = this.usuario.envie ();

                if (comunicado==null)
                    return;
                else if (comunicado instanceof PedidoDeCapacidade)
                {
                    System.out.println ("[LOG] Recebi um "+comunicado);

                    this.usuario.receba (new Capacidade (Runtime.getRuntime().availableProcessors()));
                }
                else if (comunicado instanceof PedidoDeOrdenacao)
                {
                    PedidoDeOrdenacao pedido = (PedidoDeOrdenacao)comunicado;

                    System.out.println ("[LOG] Recebi um pedido de "+pedido);

                    long         inicio   = System.nanoTime ();
                    Vector<Byte> ordenado = OrdenadorParalelo.ordene (pedido.getVetor());
                    long         tempo    = System.nanoTime () - inicio;

                    System.out.println ("[LOG] Ordenacao feita em "+(tempo/1000000.0)+" ms; respondendo");

                    this.usuario.receba (new OrdenacaoPronta (ordenado));
                }
                else if (comunicado instanceof PedidoDeMergeamento)
                {
                    PedidoDeMergeamento pedido = (PedidoDeMergeamento)comunicado;

                    System.out.println ("[LOG] Recebi um pedido de "+pedido);

                    Vector<Byte> mergeado = OrdenadorParalelo.mergeie (pedido.getVetA(), pedido.getVetB());

                    System.out.println ("[LOG] Mergeamento feito; respondendo");

                    this.usuario.receba (new MergeamentoPronto (mergeado));
                }
                else if (comunicado instanceof PedidoParaSair)
                {
                    System.out.println ("[LOG] O cliente informou que esta encerrando");

                    synchronized (this.usuarios)
                    {
                        this.usuarios.remove (this.usuario);
                    }
                    this.usuario.adeus();
                    return; // ADAPTACAO: termina a supervisora (a aceitadora esta no join)
                }
            }
        }
        catch (Exception erro)
        {
            // cliente caiu ou faltou memoria: encerra o atendimento deste cliente
            System.out.println ("[LOG] Atendimento interrompido: "+erro.getMessage());

            synchronized (this.usuarios)
            {
                this.usuarios.remove (this.usuario);
            }

            try
            {
                transmissor.close ();
                receptor   .close ();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }
    }
}
