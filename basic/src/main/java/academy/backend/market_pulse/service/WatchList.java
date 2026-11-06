package academy.backend.market_pulse.service;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

public class WatchList implements Iterable<String> {

    private Set<String> watchedTickets = new LinkedHashSet<>();

    public boolean add(String ticker) {
        return watchedTickets.add(ticker);
    }

    @Override
    public Iterator<String> iterator() {
        return watchedTickets.iterator();
    }
}
