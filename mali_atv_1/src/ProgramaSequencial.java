import java.util.Random;
import utils.Teclado;
import utils.Vector;

// Versão SEM paralelismo: a própria main ordena o vetor inteiro
// com MergeSort recursivo, sem nenhuma thread ordenadora/mergeadora.
// Serve para comparar o tempo com o programa paralelo.
public class ProgramaSequencial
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

    private static Vector<Byte> mergeSort (Vector<Byte> vet)
    {
        // caso base: 0 ou 1 elemento já está ordenado
        if (vet.size()<=1)
            return vet;

        int meio = vet.size()/2;

        Vector<Byte> esquerda = new Vector<Byte> ();
        Vector<Byte> direita  = new Vector<Byte> ();

        for (int i=0; i<meio; i++)
            esquerda.add (vet.get(i));

        for (int i=meio; i<vet.size(); i++)
            direita.add (vet.get(i));

        // chamadas recursivas
        esquerda = mergeSort (esquerda);
        direita  = mergeSort (direita);

        return intercale (esquerda, direita);
    }

    private static Vector<Byte> intercale (Vector<Byte> a, Vector<Byte> b)
    {
        Vector<Byte> ret = new Vector<Byte> ();

        int i=0, j=0;

        while (i<a.size() && j<b.size())
        {
            if (a.get(i).compareTo(b.get(j))<=0)
            {
                ret.add (a.get(i));
                i++;
            }
            else
            {
                ret.add (b.get(j));
                j++;
            }
        }

        while (i<a.size())
        {
            ret.add (a.get(i));
            i++;
        }

        while (j<b.size())
        {
            ret.add (b.get(j));
            j++;
        }

        return ret;
    }

    public static void main (String[] args)
    {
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

            int opcao;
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

            // ===================== ORDENAÇÃO SEQUENCIAL =====================
            System.out.println ("[LOG] Iniciando ordenacao sequencial (sem threads)...");

            long inicio = System.nanoTime ();
            Vector<Byte> ordenado = mergeSort (vetor);
            long fim = System.nanoTime ();
            long tempo = fim - inicio;

            System.out.println ("[LOG] Ordenacao concluida!");

            // ===================== MENU =====================
            for (;;)
            {
                System.out.println ();
                System.out.println ("========== MENU ==========");
                System.out.println ("1 - Mostrar o vetor inteiro");
                System.out.println ("2 - Mostrar um pedaco do vetor");
                System.out.println ("3 - Mostrar o tempo da ordenacao sequencial");
                System.out.println ("0 - Sair");
                opcao = leiaInteiro ("Opcao: ");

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
                        System.out.println ("Tempo da ordenacao sequencial: " + tempo + " ns (" +
                                (tempo/1000000.0) + " ms)");
                        break;

                    case 0:
                        System.out.println ("Fim do programa.");
                        return;

                    default:
                        System.out.println ("Opcao invalida!");
                }
            }
        }
        catch (OutOfMemoryError erro)
        {
            System.out.println ("Memoria insuficiente para esse tamanho de vetor!");
        }
        catch (Exception erro)
        {
            System.out.println ("Erro: " + erro.getMessage());
        }
    }
}