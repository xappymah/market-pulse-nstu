package academy.backend.market_pulse.service;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

public class WatchList implements Iterable<String> {

    private final Set<String> watchedTickets = new LinkedHashSet<>();

    public boolean add(String ticker) {
        return watchedTickets.add(ticker.toUpperCase());
    }

    public boolean contains(String ticker) {
        return watchedTickets.contains(ticker.toUpperCase());
    }

    public Set<String> tickers() {
        return Collections.unmodifiableSet(watchedTickets);
    }

    @Override
    public Iterator<String> iterator() {
        return watchedTickets.iterator();
    }
}
