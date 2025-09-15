package com.huobi.mercury.risk.infrastructure.contract.dto;

import lombok.Data;

import java.util.List;

/**
 * near链包含receipt的交易信息
 *
 * @author zenghaifei
 * @version 1.0, 2022/5/21
 */
@Data
public class NearTransactionWithReceipts extends NearTransaction {
    private List<Receipt> receipts;

    @Data
    public static class Receipt {
        private String predecessor_id;
        private Action receipt;
        private String receipt_id;
        private String receiver_id;

        @Data
        public static class Action {
            private List<ActionWrapper> actions;
            private String gas_price;
            private List<String> input_data_ids;
            private List<String> output_data_receivers;
            private String signer_id;
            private String signer_public_key;
        }
    }
}
