package com.huobi.mercury.bas.dto;

import com.huobi.mercury.bas.persistence.entity.UserProjectLendingEntity;
import com.huobi.mercury.dataware.enums.UserProjectLendingRecordTypeEnum;
import com.huobi.mercury.support.common.utils.BigDecimalUtils;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

/**
 * @author xueqi
 * @date 2022/2/25
 */
@Getter
@Accessors(fluent = true)
public class UserLendingProjectInfoDTO {
	/**
	 * 用户地址
	 */
	private String     userAddr;
	/**
	 * 交易链
	 */
	private String     chain;
	/**
	 * 矿池名称
	 */
	private String     poolName;
	/**
	 * 矿池地址
	 */
	private String     poolAddress;
	/**
	 * 投资项目
	 */
	private String     projectCode;
	/**
	 * 资金类型：pendingreward、supply、borrow、claimReward、health
	 */
	private String     type;
	/**
	 * 币种
	 */
	private String     symbol;
	/**
	 * 数量
	 */
	private BigDecimal amount;
	/**
	 * 数量 U本位价值
	 */
	private BigDecimal amountValue;
	/**
	 * 利息
	 */
	private BigDecimal interest;
	/**
	 * 利息 U本位价值
	 */
	private BigDecimal interestValue;

	public UserLendingProjectInfoDTO(UserProjectLendingEntity entity) {
		this.userAddr = entity.getUserAddr();
		this.chain = entity.getChain();
		this.poolName = entity.getPoolName();
		this.poolAddress = entity.getPoolAddress();
		this.projectCode = entity.getProjectCode();
		this.type = entity.getType();
		this.symbol = entity.getSymbol();
		this.amount = BigDecimalUtils.safeGetValue(entity.getAmount());

		BigDecimal price = BigDecimalUtils.safeGetValue(entity.getPrice());
		// 已领取收益的amount就是U本位价值
		if (StringUtils.equalsIgnoreCase(UserProjectLendingRecordTypeEnum.CLAIM_REWARD.getCode(), entity.getType())) {
			this.amountValue = this.amount;
		} else {
			this.amountValue = this.amount.multiply(price);
		}
		this.interest = BigDecimalUtils.safeGetValue(entity.getInterest());
		this.interestValue = this.interest.multiply(price);
	}
}
