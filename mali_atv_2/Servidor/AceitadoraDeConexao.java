import java.net.*;
import java.util.*;

public class AceitadoraDeConexao extends Thread
{
    private ServerSocket        pedido;
    private ArrayList<Parceiro> usuarios;

    public AceitadoraDeConexao
    (String porta, ArrayList<Parceiro> usuarios)
    throws Exception
    {
        if (porta==null)
            throw new Exception ("Porta ausente");

        try
        {
            this.pedido =
            new ServerSocket (Integer.parseInt(porta));
        }
        catch (Exception  erro)
        {
            throw new Exception ("Porta invalida");
        }

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.usuarios = usuarios;
    }

    public void run ()
    {
        for(;;)
        {
            Socket conexao=null;
            try
            {
                conexao = this.pedido.accept();
            }
            catch (Exception erro)
            {
                continue;
            }

            System.out.println ("\n[LOG] Cliente conectado: "+conexao.getInetAddress().getHostAddress());

            SupervisoraDeConexao supervisoraDeConexao=null;
            try
            {
                supervisoraDeConexao =
                new SupervisoraDeConexao (conexao, usuarios);
            }
            catch (Exception erro)
            {} // sei que passei parametros corretos para o construtor
            supervisoraDeConexao.start();

            // ADAPTACAO: atende apenas UM cliente por vez; so volta a aceitar
            // conexoes quando o cliente atual informar que esta encerrando
            // (PedidoParaSair), o que termina a SupervisoraDeConexao
            try
            {
                supervisoraDeConexao.join();
            }
            catch (InterruptedException erro)
            {}

            System.out.println ("[LOG] Cliente encerrou; aguardando o proximo...\n");
        }
    }
}
