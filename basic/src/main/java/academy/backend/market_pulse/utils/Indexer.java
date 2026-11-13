package academy.backend.market_pulse.utils;

public class Indexer<T> {

    private int nextIdx = 0;

    public Indexer(int nextIdx) {
        this.nextIdx = nextIdx;
    }

    public Indexed<T> wrap(T obj) {
        return new Indexed<>(nextIdx++, obj);
    }

    public static class Indexed<T> {
        private final int idx;
        private final T obj;

        private Indexed(int idx, T obj) {
            this.idx = idx;
            this.obj = obj;
        }

        public int getIdx() {
            return idx;
        }

        public T getObj() {
            return obj;
        }
    }
}
