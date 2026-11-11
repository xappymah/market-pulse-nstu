package academy.backend.market_pulse.config;

import academy.backend.market_pulse.client.TInvestApiClient;
import academy.backend.market_pulse.exception.TInvestApiException;

public class TInvestClientConfig {

    private final TInvestApiProperties properties;
    private final Class<? extends TInvestApiClient> clientClass;

    public TInvestClientConfig(
            TInvestApiProperties properties,
            Class<? extends TInvestApiClient> clientClass) {
        this.properties = properties;
        this.clientClass = clientClass;
    }

    public TInvestApiClient createClient() {
        try {
            return clientClass.getConstructor(TInvestApiProperties.class).newInstance(properties);
        } catch (ReflectiveOperationException e) {
            throw new TInvestApiException("Не удалось создать клиент " + clientClass.getName(), e);
        }
    }
}
