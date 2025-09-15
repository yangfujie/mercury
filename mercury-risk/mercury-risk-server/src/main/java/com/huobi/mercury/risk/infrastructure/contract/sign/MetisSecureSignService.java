package com.huobi.mercury.risk.infrastructure.contract.sign;

import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MetisSecureSignService extends SecureSignService {

    public MetisSecureSignService() {
        super(ChainTypeEnum.METIS);
    }

    @Override
    public String signContract(String from, String to, String rawData, String nonce, String id, String gas, String gasLimit,String decimal,String amount) {
        return sign(
                "metis",
                "metis",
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
