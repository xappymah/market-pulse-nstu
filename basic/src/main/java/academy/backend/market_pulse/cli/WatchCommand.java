package academy.backend.market_pulse.cli;

import academy.backend.market_pulse.repository.InstrumentRepository;
import academy.backend.market_pulse.service.WatchList;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.concurrent.Callable;

@Command(name = "watch", description = "Добавление в список отслеживаемого")
public class WatchCommand implements Callable<Integer> {

    @Parameters(index = "0", arity = "0..1", description = "Тикер инструмента")
    private String ticker;

    private WatchList watchList;

    public WatchCommand(WatchList watchList) {
        this.watchList = watchList;
    }

    @Override
    public Integer call() {
        if (ticker == null) {
            for (String ticker : watchList) {
                System.out.println(ticker);
            }
        } else {
            if (watchList.add(ticker)) {
                System.out.println("Добавлен в список отслеживаемого: " + ticker);
            } else {
                System.out.println("Уже есть в списке отслеживаемого: " + ticker);
            }
        }

        return 0;
    }
}
