import java.net.*;
import java.io.*;
import java.util.*;
import utils.Teclado;
import utils.Vector;

// Uso: java Cliente host:porta [host:porta ...]
// Ex.: java Cliente localhost:3000 192.168.0.11:3000
public class Cliente
{
    public static final int PORTA_PADRAO = 3000;

    // ======================== (vieram da atividade 1) ========================
    private static byte leiaByte (String msg)
    {
        for (;;)
        {
            System.out.print (msg);
            try
            {
                return Teclado.getUmByte ();
            }
            catch (Exception erro)
            {
                System.out.println (erro.getMessage() + " Digite um valor de -128 a 127.");
            }
        }
    }

    private static int leiaInteiro (String msg)
    {
        for (;;)
        {
            System.out.print (msg);
            try
            {
                return Teclado.getUmInt ();
            }
            catch (Exception erro)
            {
                System.out.println (erro.getMessage() + " Digite um numero inteiro.");
            }
        }
    }

    // ======== conexao com um servidor (como no Cliente do exemplo 1) ========
    private static Parceiro conecte (String hostEPorta) throws Exception
    {
        String host  = hostEPorta;
        int    porta = Cliente.PORTA_PADRAO;

        int doisPontos = hostEPorta.lastIndexOf(':');
        if (doisPontos!=-1)
        {
            host  = hostEPorta.substring (0, doisPontos);
            porta = Integer.parseInt (hostEPorta.substring(doisPontos+1));
        }

        Socket conexao = new Socket (host, porta);

        // ADAPTACAO: com buffer (bem mais rapido para vetores grandes); o flush
        // manda o cabecalho logo, senao cliente e servidor esperam um pelo outro
        ObjectOutputStream transmissor =
        new ObjectOutputStream(
        new BufferedOutputStream(
        conexao.getOutputStream()));
        transmissor.flush();

        // se o servidor estiver atendendo outro cliente, ficamos parados aqui
        // ate ele terminar e nos aceitar
        ObjectInputStream receptor =
        new ObjectInputStream(
        new BufferedInputStream(
        conexao.getInputStream()));

        return new Parceiro (conexao, receptor, transmissor);
    }

    // informa a todos os servidores que estamos encerrando o uso deles
    private static void saia (ArrayList<Parceiro> servidores)
    {
        for (Parceiro servidor:servidores)
        {
            try
            {
                servidor.receba (new PedidoParaSair ());
                servidor.adeus  ();
            }
            catch (Exception erro)
            {}
        }
        servidores.clear();
    }

    public static void main (String[] args)
    {
        if (args.length<1)
        {
            System.err.println ("Uso esperado: java Cliente host:porta [host:porta ...]");
            System.err.println ("Exemplo:      java Cliente localhost:3000 192.168.0.11:3000\n");
            return;
        }

        ArrayList<Parceiro> servidores    = new ArrayList<Parceiro> ();
        ArrayList<String>   nomes         = new ArrayList<String>   ();
        ArrayList<Integer>  processadores = new ArrayList<Integer>  ();

        Vector<Byte> ordenado = null;
        long         tempo    = 0;
        int          opcao;

        try
        {
            // ===================== LEITURA DO VETOR (atividade 1) =====================
            int qtd;
            do
            {
                qtd = leiaInteiro ("Quantos elementos deseja no vetor? ");
                if (qtd<=0) System.out.println ("A quantidade deve ser maior que zero!");
            }
            while (qtd<=0);

            do
            {
                System.out.println ("1 - Digitar os elementos");
                System.out.println ("2 - Gerar os elementos aleatoriamente");
                opcao = leiaInteiro ("Opcao: ");
            }
            while (opcao!=1 && opcao!=2);

            Vector<Byte> vetor = new Vector<Byte> ();

            if (opcao==1)
            {
                for (int i=0; i<qtd; i++)
                    vetor.add (leiaByte ("Elemento [" + i + "] (-128 a 127): "));
            }
            else
            {
                Random sorteador = new Random ();
                for (int i=0; i<qtd; i++)
                    vetor.add ((byte)(sorteador.nextInt (256) - 128)); // de -128 a 127
                System.out.println ("[LOG] " + qtd + " elementos gerados aleatoriamente.");
            }

            // ============ CONEXAO COM OS SERVIDORES INFORMADOS EM args ============
            for (String hostEPorta:args)
            {
                System.out.println ("[LOG] Conectando a "+hostEPorta+
                                    " (se estiver atendendo outro cliente, aguardaremos)...");
                try
                {
                    Parceiro servidor = conecte (hostEPorta);

                    // pergunta o poder computacional do servidor
                    servidor.receba (new PedidoDeCapacidade ());
                    Comunicado comunicado = servidor.envie ();

                    if (!(comunicado instanceof Capacidade))
                    {
                        System.err.println ("Resposta inesperada de "+hostEPorta+"; ignorado.");
                        servidor.adeus ();
                        continue;
                    }

                    int proc = ((Capacidade)comunicado).getProcessadores();

                    servidores   .add (servidor);
                    nomes        .add (hostEPorta);
                    processadores.add (proc);

                    System.out.println ("[LOG] Conectado a "+hostEPorta+" -> "+proc+" processador(es)");
                }
                catch (Exception erro)
                {
                    System.err.println ("Nao foi possivel usar o servidor "+hostEPorta+"; ignorado.");
                }
            }

            if (servidores.isEmpty())
            {
                System.err.println ("Nenhum servidor disponivel!\n");
                return;
            }

            // ==== DIVISAO PROPORCIONAL AO PODER COMPUTACIONAL DE CADA SERVIDOR ====
            int  s         = servidores.size();
            long totalProc = 0;
            for (int proc:processadores) totalProc += proc;

            int[] tamanhos = new int [s];
            int   distrib  = 0;
            for (int i=0; i<s; i++)
            {
                tamanhos[i] = (int)((long)qtd * processadores.get(i) / totalProc);
                distrib    += tamanhos[i];
            }

            // a sobra do arredondamento (sempre menos que s elementos)
            // vai, 1 a 1, para os servidores mais fortes
            boolean[] ganhou = new boolean [s];
            for (int sobra=qtd-distrib; sobra>0; sobra--)
            {
                int maisForte = -1;
                for (int i=0; i<s; i++)
                    if (!ganhou[i] && (maisForte==-1 || processadores.get(i)>processadores.get(maisForte)))
                        maisForte = i;

                tamanhos[maisForte]++;
                ganhou  [maisForte] = true;
            }

            ArrayList<ConversaComServidor> conversas = new ArrayList<ConversaComServidor> ();
            ArrayList<Integer>             donos     = new ArrayList<Integer> (); // servidor de cada pedaco

            int pos = 0;
            for (int i=0; i<s; i++)
            {
                System.out.println ("[LOG] "+nomes.get(i)+" ("+processadores.get(i)+
                                    " proc.) recebera "+tamanhos[i]+" elemento(s)");

                if (tamanhos[i]==0) continue; // vetor pequeno demais para usar este servidor

                Vector<Byte> pedaco = new Vector<Byte> ();
                for (int j=0; j<tamanhos[i]; j++)
                    pedaco.add (vetor.get(pos++));

                conversas.add (new ConversaComServidor (servidores.get(i), nomes.get(i),
                                                        new PedidoDeOrdenacao (pedaco)));
                donos    .add (i);
            }

            vetor = null; // o vetor original nao e mais necessario; libera memoria

            // ===================== ORDENACAO DISTRIBUIDA =====================
            long inicio = System.nanoTime ();

            // dispara todas as conversas ao mesmo tempo...
            for (ConversaComServidor conversa:conversas)
                conversa.start();

            // ...e espera todas terminarem
            for (ConversaComServidor conversa:conversas)
                conversa.join();

            @SuppressWarnings("unchecked")
            Vector<Byte>[] resultados = new Vector [conversas.size()];
            int[]          dono       = new int    [conversas.size()];
            for (int p=0; p<resultados.length; p++)
            {
                if (!conversas.get(p).deuCerto())
                    throw new Exception ("Um servidor falhou; o resultado seria incompleto!");

                resultados[p] = conversas.get(p).getResultado();
                dono      [p] = donos.get(p);
            }

            // ============ RODADAS DE MERGEAMENTO (feitas pelos servidores) ============
            // como na atividade 1, mas cada par e mergeado por um servidor:
            // o par (2m, 2m+1) vai para o servidor que ordenou o pedaco 2m,
            // assim nenhum servidor recebe dois pedidos na mesma rodada
            int rodada = 0;
            while (resultados.length>1)
            {
                rodada++;

                int     qtdMerg  = resultados.length/2;
                boolean temImpar = resultados.length%2==1;

                ConversaComServidor[] mergeamentos = new ConversaComServidor [qtdMerg];
                for (int m=0; m<qtdMerg; m++)
                    mergeamentos[m] = new ConversaComServidor (servidores.get(dono[2*m]), nomes.get(dono[2*m]),
                                      new PedidoDeMergeamento (resultados[2*m], resultados[2*m+1]));

                for (int m=0; m<qtdMerg; m++)
                    mergeamentos[m].start();

                // espera a rodada inteira terminar antes de comecar a proxima
                for (int m=0; m<qtdMerg; m++)
                    mergeamentos[m].join();

                @SuppressWarnings("unchecked")
                Vector<Byte>[] novos      = new Vector [qtdMerg + (temImpar ? 1 : 0)];
                int[]          novosDonos = new int    [novos.length];
                for (int m=0; m<qtdMerg; m++)
                {
                    if (!mergeamentos[m].deuCerto())
                        throw new Exception ("Um servidor falhou; o resultado seria incompleto!");

                    novos     [m] = mergeamentos[m].getResultado();
                    novosDonos[m] = dono[2*m];
                }

                if (temImpar)
                {
                    novos     [qtdMerg] = resultados[resultados.length-1];
                    novosDonos[qtdMerg] = dono      [resultados.length-1];
                }

                System.out.println ("[LOG] Rodada "+rodada+" de mergeamento concluida");

                resultados = novos;
                dono       = novosDonos;
            }

            ordenado = resultados[0];

            long fim = System.nanoTime ();
            tempo = fim - inicio;

            System.out.println ("[LOG] Ordenacao distribuida concluida!");
        }
        catch (OutOfMemoryError erro)
        {
            System.err.println ("Memoria insuficiente para esse tamanho de vetor!");
            System.err.println ("Use um vetor menor ou rode com: java -Xmx8G Cliente ...");
            return;
        }
        catch (InterruptedException erro)
        {
            System.err.println ("A espera (join) pelas threads foi interrompida!");
            return;
        }
        catch (Exception erro)
        {
            System.err.println ("Erro: "+erro.getMessage());
            return;
        }
        finally
        {
            // libera os servidores para atenderem outros clientes
            saia (servidores);
        }

        // ===================== MENU (atividade 1) =====================
        for (;;)
        {
            System.out.println ();
            System.out.println ("========== MENU ==========");
            System.out.println ("1 - Mostrar o vetor inteiro");
            System.out.println ("2 - Mostrar um pedaco do vetor");
            System.out.println ("3 - Mostrar o tempo da ordenacao distribuida");
            System.out.println ("0 - Sair");
            opcao = leiaInteiro ("Opcao: ");

            try
            {
                switch (opcao)
                {
                    case 1:
                        // StringBuilder em vez do toString do Vector, que concatena
                        // String com + e fica lentissimo para vetores grandes
                        StringBuilder tudo = new StringBuilder ("[");
                        for (int i=0; i<ordenado.size(); i++)
                        {
                            tudo.append (ordenado.get(i));
                            if (i<ordenado.size()-1) tudo.append (", ");
                        }
                        tudo.append ("]");
                        System.out.println (tudo);
                        break;

                    case 2:
                        int de  = leiaInteiro ("Da posicao (0 a " + (ordenado.size()-1) + "): ");
                        int ate = leiaInteiro ("Ate a posicao (0 a " + (ordenado.size()-1) + "): ");

                        if (de<0 || ate>ordenado.size()-1 || de>ate)
                        {
                            System.out.println ("Intervalo invalido!");
                            break;
                        }

                        StringBuilder sb = new StringBuilder ("[");
                        for (int i=de; i<=ate; i++)
                        {
                            sb.append (ordenado.get(i));
                            if (i<ate) sb.append (", ");
                        }
                        sb.append ("]");
                        System.out.println (sb);
                        break;

                    case 3:
                        System.out.println ("Tempo da ordenacao distribuida (inclui envio pela rede): " +
                                tempo + " ns (" + (tempo/1000000.0) + " ms)");
                        break;

                    case 0:
                        System.out.println ("Obrigado por usar este programa!");
                        return;

                    default:
                        System.out.println ("Opcao invalida!");
                }
            }
            catch (OutOfMemoryError erro)
            {
                System.out.println ("Vetor grande demais para imprimir inteiro! Use a opcao 2 (pedaco).");
            }
        }
    }
}
