package academy.backend.market_pulse.repository;

import java.util.*;

import academy.backend.market_pulse.exception.DuplicateTickerException;
import academy.backend.market_pulse.model.Instrument;

/**
 * Хранилище инструментов поверх внутреннего массива фиксированного размера. Перебор — через
 * {@link Iterable}/{@link Iterator}, без раскрытия массива наружу. Заглушка: подключение
 * реального источника данных запланировано на семинар 5.
 */
public class InstrumentRepository implements Iterable<Instrument> {

    private final Map<String, Instrument> instruments = new HashMap<>();

    public void add(Instrument instrument) {
        if (findByTicker(instrument.getTicker()).isPresent()) {
            throw new DuplicateTickerException(instrument.getTicker());
        }
        instruments.put(instrument.getTicker(), instrument);
    }

    public Optional<Instrument> findByTicker(String ticker) {
        return Optional.ofNullable(instruments.get(ticker));
    }

    @Override
    public Iterator<Instrument> iterator() {
        return instruments.values().iterator();
    }
}
