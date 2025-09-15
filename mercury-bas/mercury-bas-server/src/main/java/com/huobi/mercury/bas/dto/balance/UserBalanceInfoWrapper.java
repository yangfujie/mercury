package com.huobi.mercury.bas.dto.balance;

import com.huobi.mercury.bas.dto.AmountValueDTO;
import com.huobi.mercury.bas.dto.ChainSymbolDTO;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xueqi
 * @date 2022/2/27
 */
@Data
public class UserBalanceInfoWrapper {

	protected List<UserBalanceInfoDTO> list;

	public UserBalanceInfoWrapper(List<UserBalanceInfoDTO> list) {
		this.list = list == null ? new ArrayList<>(0) : list;
	}

	/**
	 * 计算总余额U本位价值
	 *
	 * @return
	 */
	public BigDecimal calcTotalBalanceValue() {
		if (CollectionUtils.isEmpty(list)) return BigDecimal.ZERO;

		BigDecimal totalBalanceValue = list.stream().map(UserBalanceInfoDTO::balanceValue).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
		return totalBalanceValue;
	}

	/**
	 * 计算总资产 - 以symbol分组
	 *
	 * @return (symbol, [amount, U本位价值])
	 */
	public Map<String, AmountValueDTO> calcTotalBalanceWithSymbolGroup() {
		Map<String, AmountValueDTO> resultMapper = new HashMap<>();

		this.calcTotalBalanceWithChainSymbolGroup().entrySet().forEach(chainSymbolAmountValueEntry -> {
			String         symbol                 = chainSymbolAmountValueEntry.getKey().getSymbol();
			AmountValueDTO chainSymbolAmountValue = chainSymbolAmountValueEntry.getValue();

			AmountValueDTO amountValueDTO = resultMapper.computeIfAbsent(symbol, key -> new AmountValueDTO());
			amountValueDTO.addAmount(chainSymbolAmountValue.amount())
					.addValue(chainSymbolAmountValue.value());
		});

		return resultMapper;
	}

	/**
	 * 计算总资产 - 以 chain - symbol 分组
	 *
	 * @return
	 */
	public Map<ChainSymbolDTO, AmountValueDTO> calcTotalBalanceWithChainSymbolGroup() {
		Map<ChainSymbolDTO, AmountValueDTO> resultMapper = new HashMap<>();

		list.forEach(userBalanceInfo -> {
			ChainSymbolDTO chainSymbol = new ChainSymbolDTO(userBalanceInfo.chain(), userBalanceInfo.symbol());

			AmountValueDTO amountValue = resultMapper.computeIfAbsent(chainSymbol, key -> new AmountValueDTO());
			amountValue.addAmount(userBalanceInfo.balance())
					.addValue(userBalanceInfo.balanceValue());
		});

		return resultMapper;
	}

	/**
	 * 根据chain汇总总资产U本位价格
	 *
	 * @return
	 */
	public Map<String, BigDecimal> calcTotalBalanceValueWithChainGroup() {
		Map<String, BigDecimal> resultMapper = new HashMap<>();

		if (!CollectionUtils.isEmpty(list)) {
			list.forEach(userBalanceInfoDTO -> {
				BigDecimal totalBalanceValue = resultMapper
						.computeIfAbsent(userBalanceInfoDTO.chain(), chain -> BigDecimal.ZERO);
				totalBalanceValue = totalBalanceValue.add(userBalanceInfoDTO.balanceValue());
				resultMapper.put(userBalanceInfoDTO.chain(), totalBalanceValue);
			});
		}
		return resultMapper;
	}
}
