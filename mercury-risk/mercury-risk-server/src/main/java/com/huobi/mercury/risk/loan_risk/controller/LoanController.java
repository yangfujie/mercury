package com.huobi.mercury.risk.loan_risk.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageInfo;
import com.huobi.mercury.risk.authuser.util.OperatorUtil;
import com.huobi.mercury.risk.infrastructure.common.CommonResult;
import com.huobi.mercury.risk.infrastructure.common.NumberConstant;
import com.huobi.mercury.risk.infrastructure.enums.ChainTypeEnum;
import com.huobi.mercury.risk.infrastructure.exception.BizCode;
import com.huobi.mercury.risk.infrastructure.util.BeanCopyUtils;
import com.huobi.mercury.risk.loan_risk.dto.*;
import com.huobi.mercury.risk.loan_risk.entity.Loan;
import com.huobi.mercury.risk.loan_risk.entity.LoanConfig;
import com.huobi.mercury.risk.loan_risk.entity.LoanItem;
import com.huobi.mercury.risk.loan_risk.enums.AppointRepayWayEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanBorrowStatusEnum;
import com.huobi.mercury.risk.loan_risk.enums.LoanStatusEnum;
import com.huobi.mercury.risk.loan_risk.service.LoanConfigService;
import com.huobi.mercury.risk.loan_risk.service.LoanItemService;
import com.huobi.mercury.risk.loan_risk.service.LoanRepayService;
import com.huobi.mercury.risk.loan_risk.service.LoanService;
import com.huobi.mercury.risk.loan_risk.vo.HealthDegreeVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * com.huobi.mercury.risk.loan.controller
 *
 * @author zenghaifei
 * @version 1.0, 2022/3/14
 */
@RestController
@Slf4j
@RequestMapping("/api/loans")
@Api(tags = "借贷")
public class LoanController {
    @Resource
    private LoanConfigService loanConfigService;
    @Resource
    private LoanService loanService;
    @Resource
    private LoanItemService loanItemService;
    @Resource
    private LoanRepayService loanRepayService;

    @GetMapping("/wallet-address/list")
    @ApiOperation("获取钱包地址列表")
    public CommonResult<List<String>> listWalletAddress() {
        List<String> wallets = this.loanService.listUserAddrs();
        return CommonResult.success(wallets);
    }

    @GetMapping("/chain/list")
    @ApiOperation("获取链的类型列表")
    public CommonResult<List<String>> listChain() {
        return CommonResult.success(Arrays.stream(ChainTypeEnum.values()).map(chain -> chain.getTypeName()).collect(Collectors.toList()));
    }

    @GetMapping("/status/list")
    @ApiOperation("获取借贷状态类型列表")
    public CommonResult<List<String>> listLoanStatus() {
        return CommonResult.success(
                Arrays.stream(LoanStatusEnum.values()).map(l -> l.getTypeName())
                        .collect(Collectors.toList())
        );
    }

    @PostMapping("/list")
    @ApiOperation(value = "查询借款列表", response = LoanListDTO.class, notes = "loanStatus可选参数：pendingRepay - 待还款，repayed - 已还款")
    public CommonResult<PageInfo<LoanListDTO>> listLoans(@RequestBody ListLoansRequestDTO request) {
        Integer pageNo = request.getPageNo() == null || request.getPageNo() < 1 ? 1 : request.getPageNo();
        Integer pageSize = request.getPageSize() == null || request.getPageSize() <= 0 ? 10 : request.getPageSize();

        PageInfo<Loan> loanPageInfo = this.loanService.getPageList(request.getChains(), request.getUserAddrs(), request.getLoanStatusList(), pageNo, pageSize);
        List<LoanListDTO> loanList =
                loanPageInfo.getList().stream()
                        .map(loan -> {
                            List<LoanItem> loanItems =
                                    this.loanItemService.getByChainProjectCodeAndUserAddress(loan.getChain(), loan.getProjectCode(), loan.getUserAddr());
                            final BigDecimal toBePayedUsdValue =
                                    loanItems.stream()
                                            .map(item -> item.getBorrowAmount().multiply(item.getCurrentUsdValue()))
                                            .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
                            final Set<String> borrowCurrencySet =
                                    loanItems.stream()
                                            .map(LoanItem::getBorrowTokenSymbol)
                                            .collect(Collectors.toSet());
                            final String borrowCurrencies =
                                    StringUtils.join(borrowCurrencySet, ",");
                            return LoanListDTO.builder()
                                    .id(loan.getId())
                                    .projectCode(loan.getProjectCode())
                                    .chain(loan.getChain())
                                    .toBePayedUsdValue(toBePayedUsdValue.setScale(4, RoundingMode.DOWN).toString())
                                    .borrowCurrences(borrowCurrencies)
                                    .projectClearRate(loan.getProjectClearRate().setScale(4, RoundingMode.DOWN).toString())
                                    .currentHealthRate(loan.getCurrentHealthRate().setScale(4, RoundingMode.DOWN).toString())
                                    .userAddr(loan.getUserAddr())
                                    .loanStatus(loan.getStatus())
                                    .build();
                        })
                        .collect(Collectors.toList());
        PageInfo<LoanListDTO> resultData = new PageInfo<>();
        BeanCopyUtils.copyProperties(loanPageInfo, resultData);
        resultData.setList(loanList);

        return CommonResult.success(resultData);
    }

    @GetMapping("/items/status/list")
    @ApiOperation("查询借款项目明细的状态列表")
    public CommonResult<List<String>> listLoanItemStatus() {
        return CommonResult.success(
                Arrays.stream(LoanBorrowStatusEnum.values()).map(LoanBorrowStatusEnum::getTypeName)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/items/list-by-loan-id")
    @ApiOperation("根据借款id查询对应的各个币种借款明细")
    public CommonResult<List<LoanItemDTO>> listLoanItems(@RequestParam Long loanId,
                                                         @RequestParam(required = false) String borrowStatus,
                                                         @RequestParam(required = false) String startTime,
                                                         @RequestParam(required = false) String endTime) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:sss");
        if (startTime != null) {
            try {
                simpleDateFormat.parse(startTime);
            } catch (ParseException e) {
                return CommonResult.failed(BizCode.PARAMETER_INVALID, "startTime 格式错误");
            }
        }
        if (endTime != null) {
            try {
                simpleDateFormat.parse(endTime);
            } catch (ParseException e) {
                return CommonResult.failed(BizCode.PARAMETER_INVALID, "endTime 格式错误");
            }
        }

        Loan loan = this.loanService.getById(loanId);
        if (null == loan) {
            return CommonResult.success(Collections.emptyList());
        }
        LoanBorrowStatusEnum borrowStatusEnum = LoanBorrowStatusEnum.getLoanBorrowStatusEnum(borrowStatus);
        List<LoanItem> loanItems =
                this.loanItemService.lambdaQuery()
                        .eq(LoanItem::getChain, loan.getChain())
                        .eq(LoanItem::getProjectCode, loan.getProjectCode())
                        .eq(LoanItem::getUserAddr, loan.getUserAddr())
                        .eq(borrowStatusEnum != null, LoanItem::getStatus, borrowStatus)
                        .ge(startTime != null, LoanItem::getCreatedTime, startTime)
                        .le(endTime != null, LoanItem::getCreatedTime, endTime)
                        .orderByDesc(LoanItem::getCreatedTime)
                        .list();
        // todo:  增加合并策略
        List<LoanItemDTO> lst = loanItems.stream()
                .map(item -> LoanItemDTO.builder()
                        .loanItemId(item.getId())
                        .currency(item.getBorrowTokenSymbol())
                        .borrowApy(item.getBorrowApy().toString())
                        .toBePayedAmount(item.getBorrowAmount().toString())
                        .toBePayedUsdValue(item.getBorrowAmount().multiply(item.getCurrentUsdValue()).setScale(6, RoundingMode.DOWN).toString())
                        .borrowStatus(item.getStatus())
                        .time(item.getChangeTime().toString())
                        .build()
                )
                .collect(Collectors.toList());
        return CommonResult.success(lst);
    }

    @GetMapping("/project/list")
    @ApiOperation("查询项目列表")
    public CommonResult<List<String>> listLoanProject() {
        List<String> projectCodes = this.loanService.listProjectCodes();
        return CommonResult.success(projectCodes);
    }

    @GetMapping("/auto-repay-config/query")
    @ApiOperation("查询自动还款参数配置")
    public CommonResult<AutoRepayResDTO> queryAutoRepayConfig(@Valid @NotBlank @RequestParam String projectCode,
                                                              @Valid @NotBlank @RequestParam String chain) {
        final Optional<LoanConfig> loanConfigOpt =
                this.loanConfigService.lambdaQuery()
                        .eq(LoanConfig::getChain, chain)
                        .eq(LoanConfig::getProjectCode, projectCode)
                        .list()
                        .stream()
                        .findFirst();
        if (loanConfigOpt.isEmpty()) {
            return CommonResult.success(null);
        }
        final Optional<Loan> loanOpt = this.loanService.lambdaQuery()
                .eq(Loan::getChain, chain)
                .eq(Loan::getProjectCode, projectCode)
                .list()
                .stream()
                .findFirst();
        final String projectClearRate;
        final String currentHealthRate;
        if (loanOpt.isEmpty()) {
            projectClearRate = null;
            currentHealthRate = null;
        } else {
            projectClearRate = loanOpt.get().getProjectClearRate().toPlainString();
            currentHealthRate = loanOpt.get().getCurrentHealthRate().toPlainString();
        }

        final AutoRepayResDTO resData =
                loanConfigOpt.map(item ->
                                AutoRepayResDTO.builder()
                                        .enableStatus(item.getAutoEnable() > 0)
                                        .projectCode(item.getProjectCode())
                                        .chain(item.getChain())
                                        .projectClearRate(projectClearRate)
                                        .currentHealthRate(currentHealthRate)
                                        .triggerAutoRepayHealthRate(item.getTriggerHealthRate().toPlainString())
                                        .targetHealthRate(item.getTargetHealthRate().toPlainString())
                                        .build()
                        )
                        .get();
        return CommonResult.success(resData);
    }

    @PostMapping("/auto-repay-config/set")
    @ApiOperation("设置自动还款参数配置")
    public CommonResult<Void> setAutoRepayConfig(@RequestBody AutoRepayRequestDTO request) {
        Optional<LoanConfig> loanConfigOpt =
                this.loanConfigService.lambdaQuery()
                        .eq(LoanConfig::getChain, request.getChain())
                        .eq(LoanConfig::getProjectCode, request.getProjectCode())
                        .list()
                        .stream()
                        .findFirst();
        ChainTypeEnum chainType = ChainTypeEnum.getChainTypeEnum(request.getChain());
        if (chainType == null) {
            return CommonResult.failed(BizCode.CHAIN_TYPE_NOT_EXIST);
        }
        if (loanConfigOpt.isEmpty()) {
            LoanConfig loanConfig = LoanConfig.builder()
                    .chain(request.getChain())
                    .projectCode(request.getProjectCode())
                    .triggerHealthRate(new BigDecimal(request.getTriggerAutoRepayHealthRate()))
                    .targetHealthRate(new BigDecimal(request.getTargetHealthRate()))
                    .autoEnable(request.getEnableStatus() ? 1 : 0)
                    .creatorId(OperatorUtil.getModifyModel().getCreatorId())
                    .creatorName(OperatorUtil.getModifyModel().getCreatorName())
                    .createdTime(OperatorUtil.getModifyModel().getCreatedTime())
                    .modifierId(OperatorUtil.getModifyModel().getModifierId())
                    .modifierName(OperatorUtil.getModifyModel().getModifierName())
                    .modifiedTime(OperatorUtil.getModifyModel().getModifiedTime())
                    .build();
            this.loanConfigService.saveOrUpdate(loanConfig);
            return CommonResult.success();
        }
        this.loanConfigService.updateById(
                LoanConfig.builder()
                        .id(loanConfigOpt.map(LoanConfig::getId).get())
                        .autoEnable(request.getEnableStatus() ? 1 : 0)
                        .triggerHealthRate(new BigDecimal(request.getTriggerAutoRepayHealthRate()))
                        .targetHealthRate(new BigDecimal(request.getTargetHealthRate()))
                        .build()
        );
        return CommonResult.success();
    }

    @Operation(summary ="查询还款健康度")
    @ApiImplicitParam(name = "vo", value = "操作对象", paramType = "body", dataType = "com.huobi.mercury.risk.loan_risk.vo.HealthDegreeVo")
    @PostMapping("health-degree")
    public CommonResult<?> healthDegree(@RequestBody HealthDegreeVo vo) {

        final Loan loan = loanService.getById(vo.getLoanId());
        if (Objects.isNull(loan)){
            return CommonResult.failed(BizCode.DATA_NOT_EXIST, "loan info");
        }

        final List<AppointRepaySymbolDTO> symbolInfo = vo.getSymbolInfo();
        if (CollectionUtils.isEmpty(symbolInfo)){
            return CommonResult.failed(BizCode.DATA_NOT_EXIST, "symbolInfo");
        }

        Map<String, List<AppointRepaySymbolDTO>> symbolInfoMap = symbolInfo.stream().collect(Collectors.groupingBy(AppointRepaySymbolDTO::getTokenSymbol));


        Set<String> symbolList = symbolInfoMap.keySet();
        final List<LoanItem> loanItems = loanItemService.list(
                Wrappers.<LoanItem>lambdaQuery()
                        .eq(LoanItem::getUserAddr, loan.getUserAddr())
                        .eq(LoanItem::getProjectCode, loan.getProjectCode())
                        .eq(LoanItem::getChain, loan.getChain())
        );

        BigDecimal totalSubPrice = BigDecimal.ZERO;
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (LoanItem loanItem : loanItems){
            BigDecimal currentPrice = loanItem.getCurrentUsdValue().multiply(loanItem.getBorrowAmount());
            log.info("查询还款健康度 当前币种{} 总价值{}", loanItem.getBorrowTokenSymbol(), currentPrice);
            totalPrice = totalPrice.add(currentPrice);

            final String borrowTokenSymbol = loanItem.getBorrowTokenSymbol();
            final List<AppointRepaySymbolDTO> appointRepaySymbolS = symbolInfoMap.get(borrowTokenSymbol);
            if (Objects.isNull(appointRepaySymbolS)){
                continue;
            }
            AppointRepaySymbolDTO symbolItemVo = appointRepaySymbolS.stream().findFirst().get();

            if (symbolList.contains(borrowTokenSymbol)){
                String type = symbolItemVo.getRepayWay();
                final BigDecimal value = symbolItemVo.getValue();

                if (type.equals(AppointRepayWayEnum.BY_RATIO.getTypeName())){
                    BigDecimal ratio = value.divide(BigDecimal.valueOf(100), 18, RoundingMode.DOWN);
                    final BigDecimal curSubPrice = currentPrice.multiply(ratio);
                    totalSubPrice = totalSubPrice.add(curSubPrice);
                    log.info("查询还款健康度 当前币种{}扣减金额{}", loanItem.getBorrowTokenSymbol(), curSubPrice);
                }else if (type.equals(AppointRepayWayEnum.BY_AMOUNT.getTypeName())){
                    final BigDecimal curSubPrice = value.multiply(loanItem.getCurrentUsdValue());
                    totalSubPrice = totalSubPrice.add(curSubPrice);
                    log.info("查询还款健康度 当前币种{}扣减金额{}", loanItem.getBorrowTokenSymbol(), curSubPrice);
                }else{
                    return CommonResult.failed(BizCode.UNSUPPORTED_TYPES, type);
                }
            }
        }

        // 剩余价值
        BigDecimal surplusValue = totalPrice.subtract(totalSubPrice);
        log.info("查询还款健康度 剩余价值{} = 总价值{} - 预估扣除{}", surplusValue, totalPrice, totalSubPrice);
        if (surplusValue.compareTo(BigDecimal.ZERO) <= NumberConstant.ZERO){
            //            return CommonResult.success(BigDecimal.ZERO);
            return CommonResult.failed(BizCode.LACK_OF_BALANCE, "value");
        }

        final BigDecimal depositValueByCollateralFactor = loanRepayService.getDepositValueByCollateralFactor(loan.getChain(), loan.getUserAddr(), loan.getProjectCode());
        if (depositValueByCollateralFactor.compareTo(BigDecimal.ZERO) < 0){
            // 折算因子
            return CommonResult.failed(BizCode.DATA_NOT_EXIST, "Deposit Value Collateral Factor");
        }
        final BigDecimal result = depositValueByCollateralFactor.divide(surplusValue, 18, RoundingMode.DOWN);

        return CommonResult.success(result);
    }
}
