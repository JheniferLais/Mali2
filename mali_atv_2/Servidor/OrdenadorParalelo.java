import utils.Vector;

// É o que "sobrou" da main da atividade 1: recebe um vetor e o ordena
// PARALELAMENTE usando os processadores disponíveis na máquina
// (threads Ordenadora e depois rodadas de threads Mergeadora)
public class OrdenadorParalelo
{
    public static Vector<Byte> ordene (Vector<Byte> vetor) throws Exception
    {
        if (vetor==null) throw new Exception ("Vetor ausente");

        int qtd = vetor.size ();
        if (qtd<=1) return vetor; // nada a ordenar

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
        }

        // ===================== ORDENAÇÃO PARALELA =====================
        for (int p=0; p<n; p++)
            ordenadoras[p].start ();

        // espera TODAS as ordenadoras terminarem (join) ...
        for (int p=0; p<n; p++)
            ordenadoras[p].join ();

        // ... e só depois pega os resultados
        @SuppressWarnings("unchecked")
        Vector<Byte>[] resultados = new Vector [n];
        for (int p=0; p<n; p++)
            resultados[p] = ordenadoras[p].getResultado ();

        // ===================== RODADAS DE MISTURA =====================
        while (resultados.length>1)
        {
            int     qtdMerg  = resultados.length/2;     // cada mergeadora junta 2 resultados
            boolean temImpar = resultados.length%2==1;  // se ímpar, o último passa direto

            Mergeadora[] mergeadoras = new Mergeadora [qtdMerg];

            for (int m=0; m<qtdMerg; m++)
                mergeadoras[m] = new Mergeadora (resultados[2*m], resultados[2*m+1]);

            for (int m=0; m<qtdMerg; m++)
                mergeadoras[m].start ();

            // espera a rodada inteira terminar antes de começar a próxima
            for (int m=0; m<qtdMerg; m++)
                mergeadoras[m].join ();

            @SuppressWarnings("unchecked")
            Vector<Byte>[] novos = new Vector [qtdMerg + (temImpar ? 1 : 0)];
            for (int m=0; m<qtdMerg; m++)
                novos[m] = mergeadoras[m].getResultado ();

            if (temImpar)
                novos[qtdMerg] = resultados[resultados.length-1];

            resultados = novos;
        }

        return resultados[0];
    }

    // mergeamento de dois vetores já ordenados, feito por uma thread Mergeadora
    public static Vector<Byte> mergeie (Vector<Byte> vetA, Vector<Byte> vetB) throws Exception
    {
        Mergeadora mergeadora = new Mergeadora (vetA, vetB);
        mergeadora.start ();
        mergeadora.join  ();
        return mergeadora.getResultado ();
    }
}
