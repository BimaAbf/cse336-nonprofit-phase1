package nonprofit.patterns.adapter.payment;

import java.util.LinkedHashMap;
import java.util.Map;

import nonprofit.core.DomainException;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.vendor.payment.NilePaySdk;
import nonprofit.vendor.payment.PyramidCardApi;

/**
 * The payment gateways the system can use, each one an Adapter around a vendor SDK.
 * The setting payment.gateway picks the one in use; it is read on every charge, so changing it
 * switches processor without restarting or touching the donation code.
 */
public class PaymentGateways {

    private final Map<String, PaymentGateway> byCode = new LinkedHashMap<>();

    public PaymentGateways() {
        Configuration config = Configuration.getInstance();
        byCode.put("nilepay", new NilePayAdapter(new NilePaySdk(), config.get("payment.nilepay.merchant_id")));
        byCode.put("pyramid", new PyramidCardAdapter(new PyramidCardApi(config.get("payment.pyramid.api_key"))));
    }

    /** Gateway codes and display names, in a stable order. */
    public Map<String, String> names() {
        Map<String, String> names = new LinkedHashMap<>();
        byCode.forEach((code, gateway) -> names.put(code, gateway.name()));
        return names;
    }

    public PaymentGateway get(String code) {
        PaymentGateway gateway = byCode.get(code);
        if (gateway == null) {
            throw new DomainException("No payment gateway is configured for '" + code + "'.");
        }
        return gateway;
    }

    /** The gateway chosen in the settings (payment.gateway). */
    public PaymentGateway current() {
        return get(Configuration.getInstance().get("payment.gateway", "nilepay"));
    }
}
