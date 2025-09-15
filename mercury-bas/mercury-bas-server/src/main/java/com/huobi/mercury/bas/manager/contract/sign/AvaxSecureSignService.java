package com.huobi.mercury.bas.manager.contract.sign;

import com.huobi.mercury.dataware.enums.ExchangeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AvaxSecureSignService extends SecureSignService {

    public AvaxSecureSignService() {
        super(ExchangeEnum.AVAX);
    }

    @Override
    public String signContract(String from, String to, String rawData, String nonce, String id, String gas, String gasLimit,String decimal,String amount) {
        return sign(
                "c_chain",
                "c_chain",
                decimal,
                "starsbridge",
                "starsBridgeContract",
                from,
                to,
                gas,
                gasLimit,
                rawData,
                nonce,
                id,
                amount
        );
    }
}
