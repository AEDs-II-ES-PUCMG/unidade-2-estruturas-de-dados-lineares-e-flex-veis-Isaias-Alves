import java.util.NoSuchElementException;

public class Pilha<E> {

    private Celula<E> topo;
    private Celula<E> fundo;

    public Pilha() {
        Celula<E> sentinela = new Celula<E>();
        fundo = sentinela;
        topo = sentinela;
    }

    public boolean vazia() {
        return fundo == topo;
    }

    public void empilhar(E item) {
        topo = new Celula<E>(item, topo);
    }

    public E desempilhar() {
        E desempilhado = consultarTopo();
        topo = topo.getProximo();
        return desempilhado;
    }

    public E consultarTopo() {
        if (vazia()) {
            throw new NoSuchElementException("Nao há nenhum item na pilha!");
        }

        return topo.getItem();
    }

    public E consultarCelula(int indice) {
        if (vazia()) {
            throw new NoSuchElementException("Nao há nenhum item na pilha!");
        }
        if (indice < 0 || indice >= getTamanho()) {
            throw new IndexOutOfBoundsException("Indice fora dos limites!");
        }
        Celula<E> atual = topo;
        for (int i = 0; i < indice; i++) {
            atual = atual.getProximo();
        }
        return atual.getItem();
    }

    public int getTamanho() {
        int tamanho = 0;
        Celula<E> atual = topo;
        while (atual != fundo) {
            tamanho++;
            atual = atual.getProximo();
        }
        return tamanho;
    }

    /**
     * Cria e devolve uma nova pilha contendo os primeiros numItens elementos
     * do topo da pilha atual.
     *
     * Os elementos são mantidos na mesma ordem em que estavam na pilha original.
     * Caso a pilha atual possua menos elementos do que o valor especificado,
     * uma exceção será lançada.
     *
     * @param numItens o número de itens a serem copiados da pilha original.
     * @return uma nova instância de Pilha<E> contendo os numItens primeiros elementos.
     * @throws IllegalArgumentException se a pilha não contém numItens elementos.
     */
    public Pilha<E> subPilha(int numItens) {
        if (numItens < 0 || numItens > getTamanho()) {
            throw new IllegalArgumentException("Numero de itens invalido!");
        }
        Pilha<E> subPilha = new Pilha<E>();
        E[] itensTemporarios = (E[]) new Object[numItens];
        Celula<E> atual = topo;
        for (int i = 0; i < numItens; i++) {
            itensTemporarios[i] = atual.getItem();
            atual = atual.getProximo();
        }
        for (int i = numItens - 1; i >= 0; i--) {
            subPilha.empilhar(itensTemporarios[i]);
        }
        return subPilha;
    }
}
