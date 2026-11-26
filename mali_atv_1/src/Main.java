import java.util.Random;
import utils.Teclado;
import utils.Vector;

public class Main
{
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

    public static void main (String[] args)
    {
        Vector<Byte> ordenado = null;
        long         tempo    = 0;
        int          opcao;

        try
        {
            // ===================== LEITURA DO VETOR =====================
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

            // ============== DIVISÃO EM N PEDAÇOS (N = processadores - 1) ==============
            int n = Runtime.getRuntime().availableProcessors() - 1;
            if (n<1)   n = 1;   // máquina com 1 processador
            if (n>qtd) n = qtd; // não faz sentido ter pedaço vazio

            System.out.println ("[LOG] Processadores: " + Runtime.getRuntime().availableProcessors() +
                    " -> " + n + " thread(s) ordenadora(s)");

            int tamBase = qtd/n;
            int sobra   = qtd%n; // os primeiros 'sobra' pedaços ganham 1 elemento a mais

            Ordenadora[] ordenadoras = new Ordenadora [n];

            int pos = 0;
            for (int p=0; p<n; p++)
            {
                int tam = tamBase + (p<sobra ? 1 : 0);

                Vector<Byte> pedaco = new Vector<Byte> ();
                for (int i=0; i<tam; i++)
                    pedaco.add (vetor.get(pos++));

                ordenadoras[p] = new Ordenadora (pedaco);
                System.out.println ("[LOG] Pedaco " + p + ": " + tam + " elementos");
            }

            vetor = null; // o vetor original não é mais necessário; libera memória

            // ===================== ORDENAÇÃO PARALELA =====================
            long inicio = System.nanoTime ();

            for (int p=0; p<n; p++)
                ordenadoras[p].start ();
            System.out.println ("[LOG] " + n + " ordenadora(s) iniciada(s)");

            // espera TODAS as ordenadoras terminarem (join) ...
            for (int p=0; p<n; p++)
                ordenadoras[p].join ();
            System.out.println ("[LOG] Todas as ordenadoras terminaram");

            // ... e só depois pega os resultados
            Vector<Byte>[] resultados = new Vector [n];
            for (int p=0; p<n; p++)
                resultados[p] = ordenadoras[p].getResultado ();

            // ===================== RODADAS DE MISTURA =====================
            int rodada = 0;
            while (resultados.length>1)
            {
                rodada++;

                int     qtdMerg   = resultados.length/2;     // cada mergeadora junta 2 resultados
                boolean temImpar  = resultados.length%2==1;  // se ímpar, o último passa direto

                Mergeadora[] mergeadoras = new Mergeadora [qtdMerg];

                for (int m=0; m<qtdMerg; m++)
                    mergeadoras[m] = new Mergeadora (resultados[2*m], resultados[2*m+1]);

                for (int m=0; m<qtdMerg; m++)
                    mergeadoras[m].start ();
                System.out.println ("[LOG] Rodada " + rodada + ": " + qtdMerg + " mergeadora(s) iniciada(s)");

                // espera a rodada inteira terminar antes de começar a próxima
                for (int m=0; m<qtdMerg; m++)
                    mergeadoras[m].join ();

                Vector<Byte>[] novos = new Vector [qtdMerg + (temImpar ? 1 : 0)];
                for (int m=0; m<qtdMerg; m++)
                    novos[m] = mergeadoras[m].getResultado ();

                if (temImpar)
                    novos[qtdMerg] = resultados[resultados.length-1];

                System.out.println ("[LOG] Rodada " + rodada + " concluida");

                resultados = novos;
            }

            ordenado = resultados[0];

            long fim = System.nanoTime ();
            tempo = fim - inicio;

            System.out.println ("[LOG] Ordenacao paralela concluida!");
        }
        catch (OutOfMemoryError erro)
        {
            System.out.println ("Memoria insuficiente para esse tamanho de vetor!");
            System.out.println ("Use um vetor menor ou rode com: java -Xmx8G Programa");
            return;
        }
        catch (InterruptedException erro)
        {
            System.out.println ("A espera (join) pelas threads foi interrompida!");
            return;
        }
        catch (Exception erro)
        {
            System.out.println ("Erro: " + erro.getMessage());
            return;
        }

        // ===================== MENU =====================
        for (;;)
        {
            System.out.println ();
            System.out.println ("========== MENU ==========");
            System.out.println ("1 - Mostrar o vetor inteiro");
            System.out.println ("2 - Mostrar um pedaco do vetor");
            System.out.println ("3 - Mostrar o tempo da ordenacao paralela");
            System.out.println ("0 - Sair");
            opcao = leiaInteiro ("Opcao: ");

            try
            {
                switch (opcao)
                {
                    case 1:
                        // StringBuilder em vez do toString do Vector, que concatena
                        // String com + e fica lentíssimo para vetores grandes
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
                        System.out.println ("Tempo da ordenacao paralela: " + tempo + " ns (" +
                                (tempo/1000000.0) + " ms)");
                        break;

                    case 0:
                        System.out.println ("Fim do programa.");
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