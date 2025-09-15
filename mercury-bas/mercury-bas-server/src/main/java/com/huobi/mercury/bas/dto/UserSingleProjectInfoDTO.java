package com.huobi.mercury.bas.dto;

import com.huobi.mercury.bas.persistence.entity.UserProjectSingleEntity;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author xueqi
 * @date 2022/2/25
 */
@Getter
@Accessors(fluent = true)
public class UserSingleProjectInfoDTO {

	/**
	 * 钱包地址
	 */
	private String     userAddr;
	/**
	 * 所属链
	 */
	private String     chain;
	/**
	 * 所属项目
	 */
	private String     projectCode;
	/**
	 * 矿池名称
	 */
	private String     poolName;
	/**
	 * 矿池地址
	 */
	private String     poolAddress;
	/**
	 * 币种
	 */
	private String     symbol;
	/**
	 * 投入金额
	 */
	private BigDecimal amount;
	/**
	 * 投入金额价格
	 */
	private BigDecimal price;
	/**
	 * 投入金额U本位价值
	 */
	private BigDecimal amountValue;
	/**
	 * reward0币种
	 */
	private String     reward0Symbol;
	/**
	 * reward0已领取数量 U本位价值
	 */
	private BigDecimal reward0Claimed;
	/**
	 * reward0待领取数量
	 */
	private BigDecimal reward0Pending;
	/**
	 * reward0待领取U本位价值
	 */
	private BigDecimal reward0PendingValue;
	/**
	 * reward1币种
	 */
	private String     reward1Symbol;
	/**
	 * reward1已领取数量U本位价值
	 */
	private BigDecimal reward1Claimed;
	/**
	 * reward1待领取数量
	 */
	private BigDecimal reward1Pending;
	/**
	 * reward1待领取U本位价值
	 */
	private BigDecimal reward1PendingValue;

	public UserSingleProjectInfoDTO(UserProjectSingleEntity entity) {
		this.userAddr = entity.getUserAddr();
		this.chain = entity.getChain();
		this.projectCode = entity.getProjectCode();
		this.poolName = entity.getPoolName();
		this.poolAddress = entity.getPoolAddress();
		this.symbol = entity.getSymbol();
		this.amount = BigDecimalUtils.safeGetValue(entity.getAmount());
		this.price = BigDecimalUtils.safeGetValue(entity.getPrice());
		this.amountValue = this.amount.multiply(this.price);

		this.reward0Symbol = entity.getReward0Symbol();
		BigDecimal reward0Price = BigDecimalUtils.safeGetValue(entity.getReward0Price());
		this.reward0Claimed = BigDecimalUtils.safeGetValue(entity.getReward0Claimed());
		this.reward0Pending = BigDecimalUtils.safeGetValue(entity.getReward0Pending());
		this.reward0PendingValue = this.reward0Pending.multiply(reward0Price);

		this.reward1Symbol = entity.getReward1Symbol();
		BigDecimal reward1Price = BigDecimalUtils.safeGetValue(entity.getReward1Price());
		this.reward1Claimed = BigDecimalUtils.safeGetValue(entity.getReward1Claimed());
		this.reward1Pending = BigDecimalUtils.safeGetValue(entity.getReward1Pending());
		this.reward1PendingValue = this.reward1Pending.multiply(reward1Price);
	}
}
